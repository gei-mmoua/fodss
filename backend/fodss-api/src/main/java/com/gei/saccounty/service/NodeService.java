package com.gei.saccounty.service;

import org.springframework.stereotype.Service;

@Service
public class NodeService {

    // Simple linear computation placeholder: stage = coefficient * flow + offset
    public double computeStage(long nodeId, double flow, double coefficient, double offset) {
        return coefficient * flow + offset;
    }
}
