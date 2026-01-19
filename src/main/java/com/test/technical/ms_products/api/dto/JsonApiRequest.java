package com.test.technical.ms_products.api.dto;

public class JsonApiRequest<T> {
    private JsonApiData<T> data;

    public JsonApiRequest() {}

    public JsonApiRequest(JsonApiData<T> data) {
        this.data = data;
    }

    public JsonApiData<T> getData() { return data; }
    public void setData(JsonApiData<T> data) { this.data = data;}

}
