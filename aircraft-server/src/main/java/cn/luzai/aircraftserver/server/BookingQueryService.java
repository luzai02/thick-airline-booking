package cn.luzai.aircraftserver.server;

import cn.luzai.aircraftpojo.dto.reequest.BookingQueryRequest;
import cn.luzai.aircraftpojo.dto.response.BookingListResponse;
import cn.luzai.aircraftpojo.entity.meta.Airline;
import cn.luzai.aircraftpojo.entity.meta.Airport;
import cn.luzai.aircraftserver.ddc.DataSourceContextHolder;
import cn.luzai.aircraftserver.exception.BusinessException;
import cn.luzai.aircraftserver.mapper.AirlineMapper;
import cn.luzai.aircraftserver.mapper.AirportMapper;
import cn.luzai.aircraftserver.mapper.BookingMapper;
import cn.luzai.aircraftserver.mapper.BookingPassengerSeatMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单查询服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingQueryService {

    private final BookingMapper bookingMapper;
    private final BookingPassengerSeatMapper bookingPassengerSeatMapper;
    private final AirlineMapper airlineMapper;
    private final AirportMapper airportMapper;

    /**
     * 查询用户的订单列表（半年内）
     */
    /**
     * 查询用户的订单列表
     * 改动点：增加了 source 参数。如果传入了 source，就只查那一个库；否则（瘦客户端模式）才循环查所有库。
     */
    public List<BookingListResponse> queryUserBookings(BookingQueryRequest request, String source) {
        // ... (保留原有的校验逻辑)
        if ((request.getPhone() == null || request.getPhone().isEmpty()) &&
                (request.getIdNumber() == null || request.getIdNumber().isEmpty())) {
            throw new BusinessException("手机号和证件号至少提供一个");
        }

        LocalDateTime startTime = LocalDateTime.now().minusMonths(6);
        List<BookingListResponse> allBookings = new ArrayList<>();

        // 核心改动：确定要查询的数据源列表
        List<String> dataSources;
        if (source != null && !source.isEmpty()) {
            // 胖客户端模式：只查指定的一个库
            dataSources = List.of(source);
        } else {
            // 瘦客户端模式：后端循环查所有库
            dataSources = List.of("airline-a", "airline-b", "airline-c");
        }

        // 遍历需要查询的数据源
        for (String dataSource : dataSources) {
            try {
                DataSourceContextHolder.setDataSource(dataSource);
                // ... (保留原有的查询代码)
                List<BookingListResponse> bookings = bookingMapper.findUserBookings(
                        request.getPhone(),
                        request.getIdNumber(),
                        request.getStatus(),
                        startTime
                );
                allBookings.addAll(bookings);
            } catch (Exception e) {
                log.error("查询数据源 {} 失败", dataSource, e);
            } finally {
                DataSourceContextHolder.clearDataSource();
            }
        }

        // ... (保留原有的 enrichBookingInfo 和 enrichPassengerNames 逻辑)
        enrichBookingInfo(allBookings);
        enrichPassengerNames(allBookings);

        // 注意：胖客户端模式下，这里的排序其实只排了单个库的结果，
        // 真正的全量排序将移交给前端 JS 完成，符合实验要求。
        allBookings.sort((a, b) -> b.getBookingTime().compareTo(a.getBookingTime()));

        return allBookings;
    }

    /**
     * 补充航司和机场名称（从元数据库查询）
     */
    private void enrichBookingInfo(List<BookingListResponse> bookings) {
        if (bookings.isEmpty()) {
            return;
        }

        try {
            DataSourceContextHolder.setDataSource("meta");

            // 查询所有航司信息（缓存）
            Map<String, String> airlineNameMap = airlineMapper.findAll().stream()
                    .collect(Collectors.toMap(
                            Airline::getAirlineCode,
                            Airline::getAirlineName
                    ));

            // 查询所有机场信息（缓存）
            Map<String, String> airportNameMap = airportMapper.findAll().stream()
                    .collect(Collectors.toMap(
                            Airport::getAirportCode,
                            Airport::getAirportName
                    ));

            // 填充名称
            for (BookingListResponse booking : bookings) {
                booking.setAirlineName(airlineNameMap.get(booking.getAirlineCode()));
                booking.setDepartAirportName(airportNameMap.get(booking.getDepartAirport()));
                booking.setArrivalAirportName(airportNameMap.get(booking.getArrivalAirport()));
            }

        } finally {
            DataSourceContextHolder.clearDataSource();
        }
    }

    /**
     * 补充乘客姓名列表（从业务库查询）
     */
    private void enrichPassengerNames(List<BookingListResponse> bookings) {
        for (BookingListResponse booking : bookings) {
            try {
                // 根据航司代码确定数据源
                String dataSource = getDataSourceByAirlineCode(booking.getAirlineCode());
                DataSourceContextHolder.setDataSource(dataSource);

                // 查询乘客姓名
                List<String> passengerNames = bookingPassengerSeatMapper
                        .findPassengerNamesByBookingId(booking.getBookingId());

                booking.setPassengerNames(passengerNames);

            } catch (Exception e) {
                log.error("查询订单 {} 的乘客信息失败", booking.getBookingId(), e);
                booking.setPassengerNames(List.of("查询失败"));
            } finally {
                DataSourceContextHolder.clearDataSource();
            }
        }
    }

    /**
     * 根据航司代码获取数据源名称
     */
    private String getDataSourceByAirlineCode(String airlineCode) {
        Map<String, String> mapping = Map.of(
                "CA", "airline-a", "ZH", "airline-a", "SC", "airline-a",
                "CZ", "airline-b", "MF", "airline-b", "HU", "airline-b",
                "MU", "airline-c", "FM", "airline-c", "3U", "airline-c"
        );

        String dataSource = mapping.get(airlineCode);
        if (dataSource == null) {
            throw new BusinessException("未知的航司代码: " + airlineCode);
        }
        return dataSource;
    }
}
