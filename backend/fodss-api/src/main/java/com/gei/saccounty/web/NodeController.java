package com.gei.saccounty.web;

import com.gei.saccounty.dto.NodeDtos;
import com.gei.saccounty.service.NodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/service/nodes")
public class NodeController {

    private final NodeService nodeService;

    public NodeController(NodeService nodeService) { this.nodeService = nodeService; }

    @PostMapping("/{id}/compute")
    public ResponseEntity<NodeDtos.ComputeResponse> compute(@PathVariable Long id, @RequestBody NodeDtos.ComputeRequest req) {
        double stage = nodeService.computeStage(id, req.flow, req.coefficient, req.offset);
        return ResponseEntity.ok(new NodeDtos.ComputeResponse(stage));
    }
}
