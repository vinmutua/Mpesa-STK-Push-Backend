package com.mpesa.stkpush.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StkPushResponse {
    private String txnId;
    private String status;
    private String message;
    private String merchantRequestId;
    private String checkoutRequestId;
}
