package com.campus.trade.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.common.BusinessException;
import com.campus.trade.common.PageResult;
import com.campus.trade.dto.OrderCreateDTO;
import com.campus.trade.dto.OrderQueryDTO;
import com.campus.trade.entity.Item;
import com.campus.trade.entity.TradeOrder;
import com.campus.trade.mapper.ItemMapper;
import com.campus.trade.mapper.TradeOrderMapper;
import com.campus.trade.security.LoginUser;
import com.campus.trade.security.UserContext;
import com.campus.trade.service.OrderService;
import com.campus.trade.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单核心业务
 * 状态机：订单 PENDING → COMPLETED / CANCELLED
 *         商品 ON_SALE → RESERVED → SOLD，取消后 RESERVED → ON_SALE
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final TradeOrderMapper orderMapper;
    private final ItemMapper itemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(OrderCreateDTO dto) {
        Long buyerId = UserContext.userId();
        Item item = itemMapper.selectById(dto.getItemId());
        if (item == null) {
            throw new BusinessException("商品不存在或已删除");
        }

        // BR-01：不能买自己发布的商品
        if (Objects.equals(item.getSellerId(), buyerId)) {
            throw new BusinessException("不能购买自己发布的商品");
        }

        // BR-03：同一买家对同一商品只允许一个"待确认"订单
        Long exist = orderMapper.selectCount(Wrappers.<TradeOrder>lambdaQuery()
                .eq(TradeOrder::getItemId, item.getId())
                .eq(TradeOrder::getBuyerId, buyerId)
                .eq(TradeOrder::getStatus, "PENDING"));
        if (exist != null && exist > 0) {
            throw new BusinessException("你已提交过该商品的订单，请等待卖家确认");
        }

        // BR-04：只有"在售"状态才能下单
        if (!"ON_SALE".equals(item.getStatus())) {
            throw new BusinessException(statusTip(item.getStatus()));
        }

        // BR-02：核心并发控制。UPDATE ... WHERE status='ON_SALE' 是原子操作，
        // 并发下只有一条能更新成功，另一条影响行数为 0。
        int rows = itemMapper.reserveItem(item.getId());
        if (rows == 0) {
            throw new BusinessException("手慢了，该商品已被他人下单");
        }

        TradeOrder order = new TradeOrder();
        order.setOrderNo(generateOrderNo());
        // 订单保存标题与价格快照：卖家之后改名或调价，不影响已生成的订单
        order.setItemId(item.getId());
        order.setItemTitle(item.getTitle());
        order.setItemPrice(item.getPrice());
        order.setSellerId(item.getSellerId());
        order.setBuyerId(buyerId);
        order.setAmount(item.getPrice());
        order.setStatus("PENDING");
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);
        return orderMapper.selectOrderDetail(order.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long orderId) {
        TradeOrder order = requireOrder(orderId);
        if (!Objects.equals(order.getSellerId(), UserContext.userId())) {
            throw new BusinessException("只有卖家可以确认交易完成");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("只有待确认的订单才能确认完成");
        }
        // 带状态条件的更新，避免重复点击导致重复生效
        int rows = orderMapper.update(null, Wrappers.<TradeOrder>lambdaUpdate()
                .eq(TradeOrder::getId, orderId)
                .eq(TradeOrder::getStatus, "PENDING")
                .set(TradeOrder::getStatus, "COMPLETED")
                .set(TradeOrder::getFinishedAt, LocalDateTime.now()));
        if (rows == 0) {
            throw new BusinessException("订单状态已变化，请刷新后重试");
        }
        // 商品 RESERVED -> SOLD；更新不到则抛异常，整个事务回滚
        if (itemMapper.updateStatus(order.getItemId(), "RESERVED", "SOLD") == 0) {
            throw new BusinessException("商品状态异常，无法完成交易");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId) {
        TradeOrder order = requireOrder(orderId);
        Long userId = UserContext.userId();
        if (!Objects.equals(order.getBuyerId(), userId) && !Objects.equals(order.getSellerId(), userId)) {
            throw new BusinessException("只有买卖双方可以取消订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("只有待确认的订单才能取消");
        }
        int rows = orderMapper.update(null, Wrappers.<TradeOrder>lambdaUpdate()
                .eq(TradeOrder::getId, orderId)
                .eq(TradeOrder::getStatus, "PENDING")
                .set(TradeOrder::getStatus, "CANCELLED"));
        if (rows == 0) {
            throw new BusinessException("订单状态已变化，请刷新后重试");
        }
        // 商品回到在售，释放给其他买家
        itemMapper.updateStatus(order.getItemId(), "RESERVED", "ON_SALE");
    }

    @Override
    public PageResult<OrderVO> purchases(OrderQueryDTO query) {
        // 条件由后端强制赋值，前端无法查看别人的订单
        query.setBuyerId(UserContext.userId());
        query.setSellerId(null);
        return page(query);
    }

    @Override
    public PageResult<OrderVO> sales(OrderQueryDTO query) {
        query.setSellerId(UserContext.userId());
        query.setBuyerId(null);
        return page(query);
    }

    @Override
    public OrderVO detail(Long orderId) {
        OrderVO vo = orderMapper.selectOrderDetail(orderId);
        if (vo == null) {
            throw new BusinessException("订单不存在");
        }
        LoginUser current = UserContext.require();
        boolean related = Objects.equals(vo.getBuyerId(), current.getId())
                || Objects.equals(vo.getSellerId(), current.getId());
        if (!related && !current.isAdmin()) {
            throw new BusinessException("无权查看该订单");
        }
        return vo;
    }

    @Override
    public PageResult<OrderVO> all(OrderQueryDTO query) {
        query.setBuyerId(null);
        query.setSellerId(null);
        return page(query);
    }

    private PageResult<OrderVO> page(OrderQueryDTO query) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1 ? 10 : Math.min(query.getPageSize(), 100);
        IPage<OrderVO> result = orderMapper.selectOrderPage(new Page<>(pageNum, pageSize), query);
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    private TradeOrder requireOrder(Long orderId) {
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    private String statusTip(String status) {
        return switch (status) {
            case "RESERVED" -> "该商品已被他人预订，暂时无法下单";
            case "SOLD" -> "该商品已售出";
            case "OFF_SHELF" -> "该商品已下架";
            default -> "商品状态异常，无法下单";
        };
    }

    /** 订单号：CT + 时间 + 4 位随机数，例如 CT202512281030120529 */
    private String generateOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "CT" + time + ThreadLocalRandom.current().nextInt(1000, 10000);
    }
}
