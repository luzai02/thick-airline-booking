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
     * 胖客户端专用接口：获取全量航班数据
     * URL: /api/flights/sync/full-data
     */
    @GetMapping("/full-data")
    public ResponseEntity<List<FlightSearchResponse>> getFullFlightData(
            @RequestParam(required = false) String date) { // 前端传的是字符串

        LocalDate flightDate;
        if (date != null && !date.isEmpty()) {
            flightDate = LocalDate.parse(date);
        } else {
            flightDate = LocalDate.now();
        }

        List<FlightSearchResponse> allFlights = flightSyncService.getAllFlightsByDate(flightDate);
        return ResponseEntity.ok(allFlights);
    }
}