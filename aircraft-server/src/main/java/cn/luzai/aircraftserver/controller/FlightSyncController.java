package cn.luzai.aircraftserver.controller;

import cn.luzai.aircraftpojo.dto.response.FlightSearchResponse;
import cn.luzai.aircraftserver.server.FlightSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/flights/sync")
@RequiredArgsConstructor
public class FlightSyncController {

    private final FlightSyncService flightSyncService;

    /**
     * 获取全量航班数据（按日期）
     */
    @GetMapping("/full-data")
    public ResponseEntity<List<FlightSearchResponse>> getFullFlightData(
            @RequestParam(required = false) LocalDate date) {
        // 若不指定日期则返回当日数据
        LocalDate flightDate = date != null ? date : LocalDate.now();
        List<FlightSearchResponse> allFlights = flightSyncService.getAllFlightsByDate(flightDate);
        return ResponseEntity.ok(allFlights);
    }
}