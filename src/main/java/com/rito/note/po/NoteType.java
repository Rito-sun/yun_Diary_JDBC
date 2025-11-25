package com.rito.note.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NoteType {
    private Integer typeId;// 类型id
    private String typeName;// 类型名称
    private Integer userId;// 用户id

}
