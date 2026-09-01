package com.lifeline.lifeline_service.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalRankingResult {
    private List<HospitalRecommendation> recommendations;
    private String modelName;
    private String modelVersion;
    private String inputSnapshot;
    private String outputSnapshot;
    private RankingSource rankingSource;
    private String failureReason;
}
