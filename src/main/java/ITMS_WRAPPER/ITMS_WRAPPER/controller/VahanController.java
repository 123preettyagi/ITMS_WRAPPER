package ITMS_WRAPPER.ITMS_WRAPPER.controller;

import javax.validation.constraints.NotBlank;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ITMS_WRAPPER.ITMS_WRAPPER.dto.VahanResponse;
import ITMS_WRAPPER.ITMS_WRAPPER.service.VahanService;


@RestController
@RequestMapping("/api/vahan")
public class VahanController {

    private final VahanService vahanService;

    public VahanController(VahanService vahanService) {
        this.vahanService = vahanService;
    }

   
    @GetMapping("/getVehicleDetailsByRegnNo")
    public ResponseEntity<VahanResponse> getVehicleDetails(@RequestParam @NotBlank String regNo) {

        VahanResponse response = vahanService.getVehicleDetails(regNo);

        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }
}