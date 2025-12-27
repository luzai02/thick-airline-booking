package cn.luzai.aircraftserver.server;

import cn.luzai.aircraftpojo.dto.response.FlightSearchResponse;
import cn.luzai.aircraftserver.annotation.TargetDataSource;
import cn.luzai.aircraftserver.mapper.FlightInstanceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // 1. 导入
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j // 2. 注解
@Service
@RequiredArgsConstructor
public class FlightSyncService {

    private final FlightInstanceMapper flightInstanceMapper;

    @TargetDataSource("meta")
    public List<FlightSearchResponse> getAllFlightsByDate(LocalDate flightDate) {
        // 3. 打印日志
        log.info("正在查询数据库(Meta)获取 {} 的全量航班...", flightDate);

        return flightInstanceMapper.searchFlights(
                null,
                null,
                flightDate,
                1,
                null
        );
    }
}