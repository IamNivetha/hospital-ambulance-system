package com.lifeline.lifeline_service.hospital.service;

import com.lifeline.lifeline_service.hospital.dto.HospitalRankingRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalRankingResult;

public interface HospitalRankingService {
    HospitalRankingResult rank(HospitalRankingRequest request);
}
