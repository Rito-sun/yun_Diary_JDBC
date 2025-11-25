package com.rito.note.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Note {
    private Integer noteId;//云记ID
    private String title;//云记标题
    private String content;//云记内容
    private Integer typeId;//云记类型ID
    private Date pubTime;//发布时间
    private Float lon;//经度
    private Float lat;//纬度

    private String typeName;

}
