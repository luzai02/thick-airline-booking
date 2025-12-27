package cn.luzai.aircraftserver.server;

import cn.luzai.aircraftpojo.entity.core.Booking;
import cn.luzai.aircraftpojo.entity.enums.BookingStatus;
import cn.luzai.aircraftserver.ddc.DataSourceContextHolder;
import cn.luzai.aircraftserver.exception.BusinessException;
import cn.luzai.aircraftserver.mapper.BookingMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingCancelService {

    private final BookingMapper bookingMapper;

    // @Transactional(rollbackFor = Exception.class)
    public void cancelBooking(String bookingId, String source) {
        // 1. 切换数据源 (胖客户端核心逻辑)
        if (source != null && !source.isEmpty()) {
            DataSourceContextHolder.setDataSource(source);
        }

        try {
            // 2. 使用刚才在 Mapper XML 里新加的 findById
            Booking booking = bookingMapper.findByBookingId(bookingId);

            if (booking == null) {
                throw new BusinessException("订单不存在");
            }

            // 3. 状态判断 (严谨处理 Enum)
            // 如果你的 Enum 是 CANCELLED (双L)，请这里手动改一下
            if (BookingStatus.CANCELLED.equals(booking.getStatus())) {
                throw new BusinessException("订单已取消，请勿重复操作");
            }

            // 4. 执行取消 (直接更新状态)
            // 假设你的 Mapper 有 updateStatus 方法，如果没有，请用 updateById
            booking.setStatus(BookingStatus.CANCELLED);
            bookingMapper.updateById(booking);

            log.info("订单 {} 取消成功", bookingId);

        } finally {
            // 务必清理 ThreadLocal，防止污染后续请求
            DataSourceContextHolder.clearDataSource();
        }
    }
}