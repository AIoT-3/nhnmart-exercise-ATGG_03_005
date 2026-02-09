/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.thread.scc;

import com.nhnacademy.customer.cart.Cart;
import com.nhnacademy.customer.cart.CartItem;
import com.nhnacademy.customer.domain.Customer;
import com.nhnacademy.customer.exception.InsufficientFundsException;
import com.nhnacademy.nhnmart.product.service.ProductService;
import com.nhnacademy.thread.util.Executable;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SelfCheckoutRequest implements Executable {

    private final Customer customer;
    private final Cart cart;
    private final ProductService productService;

    public SelfCheckoutRequest(Customer customer, Cart cart, ProductService productService) {
        // TODO#9-2-1 customer, cart, productService가 null이면 IllegalArgumentException 발생
        if (customer == null) {
            throw new IllegalArgumentException("customer은 null일 수 없습니다.");
        }

        if (cart == null) {
            throw new IllegalArgumentException("cart은 null일 수 없습니다.");
        }
        if (productService == null) {
            throw new IllegalArgumentException("productService은 null일 수 없습니다.");
        }
        // TODO#9-2-2 customer, cart, productService 초기화
        this.customer = customer;
        this.cart = cart;
        this.productService = productService;
    }

    @Override
    public void execute(){

        /* TODO#9-2-3 execute 메서드를 구현합니다.
           - getTotalAmountFromCart() - 결제 금액을 계산하는 메서드
           - customer.pay() 메서드를 이용해서 결제를 진행합니다.
           - 결제할 총 금액이 < customer.money 이면 모든 제품을 반납합니다. productService.returnProduct()를 이용해서 구현합니다.
        */

        try {
            // 1초 단위로 결제를 진행합니다.
            Thread.sleep(1000);
            int total = getTotalAmountFromCart();
            customer.pay(total);

            log.info("결제 완료 : 고객 :{}, 금액 : {}", customer.getName(), total);
        } catch (InsufficientFundsException e) {
            log.error("잔액 부족: 고객={}, 부족 금액={}", customer.getName(), e.getMessage());

            for (CartItem item : cart.getCartItems()) {
                productService.returnProduct(item.getProductId(), item.getQuantity());
            }
            // TODO#9-2-3 InterruptedException 발생 시 RuntimeException을 던집니다.
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public int getTotalAmountFromCart(){
        // TODO#9-2-4 결제 금액을 계산 후 반환합니다.
        int totalAmount = 0;

        for (CartItem item : cart.getCartItems()) {
            long price = productService.getProduct(item.getProductId()).getPrice();

            totalAmount += (price * item.getQuantity());
        }

        return totalAmount;
    }
}
