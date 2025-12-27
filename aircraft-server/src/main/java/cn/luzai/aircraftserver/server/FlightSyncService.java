// FlightSyncService.java
package cn.luzai.aircraftserver.server;

import cn.luzai.aircraftpojo.dto.response.FlightSearchResponse;
import cn.luzai.aircraftserver.annotation.TargetDataSource;
import cn.luzai.aircraftserver.mapper.FlightInstanceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightSyncService {

    private final FlightInstanceMapper flightInstanceMapper;

    /**
     * 获取指定日期的全量航班数据（不带筛选条件）
     */
    @TargetDataSource("meta")
    public List<FlightSearchResponse> getAllFlightsByDate(LocalDate flightDate) {
        // 传递空值绕过原有筛选条件，获取全量数据
        return flightInstanceMapper.searchFlights(
                null,       // 不限制出发地
                null,       // 不限制目的地
                flightDate, // 按日期筛选
                1,          // 最小乘客数（避免过滤）
                null        // 不指定排序
        );
    }
}