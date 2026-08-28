package com.ic.notificationms.controller;

import com.ic.notificationms.dto.ApiResponse;
import com.ic.notificationms.dto.CcEmailRequest;
import com.ic.notificationms.dto.SimpleEmailRequest;
import com.ic.notificationms.service.EmailService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
@Validated
public class EmailController {

    private final EmailService emailService;

    @PostMapping("/simple")
    public ResponseEntity<ApiResponse> sendSimple(@Valid @RequestBody SimpleEmailRequest request) {
        emailService.sendSimpleEmail(request);
        return ResponseEntity.ok(new ApiResponse(true, "Correo enviado a " + request.to()));
    }

    @PostMapping("/cc")
    public ResponseEntity<ApiResponse> sendWithCc(@Valid @RequestBody CcEmailRequest request) {
        emailService.sendEmailWithCc(request);
        return ResponseEntity.ok(new ApiResponse(true, "Correo enviado a " + request.to() + " con copia"));
    }

    @PostMapping(value = "/attachment", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> sendWithAttachment(
            @RequestParam @NotBlank @Email String to,
            @RequestParam @NotBlank String subject,
            @RequestParam @NotBlank String body,
            @RequestParam MultipartFile attachment) {
        emailService.sendEmailWithAttachment(to, subject, body, attachment);
        return ResponseEntity.ok(new ApiResponse(true, "Correo con adjunto enviado a " + to));
    }
}
