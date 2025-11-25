package com.rito.note.vo;

import lombok.Data;

@Data
public class ResultInfo<T> {
    private Integer code;//返回结果码 1为成功 0为失败
    private String msg;//返回结果信息
    private T result;
}
