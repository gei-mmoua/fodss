package com.gei.saccounty.dto;

public class NodeDtos {
    public static class ComputeRequest {
        public double flow;
        public double coefficient = 1.0;
        public double offset = 0.0;
    }

    public static class ComputeResponse {
        public double stage;
        public ComputeResponse(double stage) { this.stage = stage; }
    }
}
