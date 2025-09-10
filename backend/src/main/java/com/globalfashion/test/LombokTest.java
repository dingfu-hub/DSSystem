package com.globalfashion.test;

import com.globalfashion.dto.response.OrderResponse;

public class LombokTest {

    public void test() {
        OrderResponse response = new OrderResponse();
        response.setOrderNumber("test"); // 测试这个setter是否存在
    }
}
