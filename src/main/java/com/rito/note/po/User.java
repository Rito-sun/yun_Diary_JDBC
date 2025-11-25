package com.rito.note.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private Integer userid;
    private String userName;
    private String password;
    private String nick;
    private String head;
    private String mood;
}
