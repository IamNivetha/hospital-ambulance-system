package com.lifeline.lifeline_service.hospital.service;

import com.lifeline.lifeline_service.hospital.dto.HospitalRankingRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalRankingResult;
import com.lifeline.lifeline_service.hospital.dto.RankingSource;
import com.lifeline.lifeline_service.hospital.dto.HospitalRecommendation;
import com.lifeline.lifeline_service.organization.entity.Organization;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service("mockHospitalRankingService")
public class MockHospitalRankingService implements HospitalRankingService {

    @Override
    public HospitalRankingResult rank(HospitalRankingRequest request) {
        List<HospitalRecommendation> recommendations = new ArrayList<>();
        
        for (Organization hospital : request.getCandidateHospitals()) {
            double score = 100.0 - (hospital.getName() != null ? hospital.getName().length() : 0);
            
            recommendations.add(HospitalRecommendation.builder()
                    .hospital(hospital)
                    .score(score)
                    .reason("Mock score computed based on hospital properties")
                    .build());
        }
        
        List<HospitalRecommendation> sortedRecs = recommendations.stream()
                .sorted((r1, r2) -> Double.compare(r2.getScore(), r1.getScore()))
                .collect(Collectors.toList());

        return HospitalRankingResult.builder()
                .recommendations(sortedRecs)
                .rankingSource(RankingSource.MOCK_FALLBACK)
                .build();
    }
}
