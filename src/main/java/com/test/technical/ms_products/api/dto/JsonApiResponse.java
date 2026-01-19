package com.test.technical.ms_products.api.dto;


import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class JsonApiResponse<T> {
    private T data;
    private Object meta;

    public JsonApiResponse() {}

    public JsonApiResponse(T data) {
        this.data = data;
    }

    public JsonApiResponse(T data, Object meta) {
        this.data = data;
        this.meta = meta;
    }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public Object getMeta() { return meta; }
    public void setMeta(Object meta) { this.meta = meta; }
}
