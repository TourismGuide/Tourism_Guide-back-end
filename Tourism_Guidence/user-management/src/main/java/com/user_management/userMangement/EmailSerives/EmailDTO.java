package com.user_management.userMangement.EmailSerives;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmailDTO {
    private String receiver;
    private String subject;
    private String body;
    private String htmlBody;
}
