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

package com.nhnacademy.nhnmart.entring;

import com.nhnacademy.customer.domain.Customer;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.util.ReflectionUtils;

import static org.junit.Assert.assertEquals;

@Slf4j
class EnteringQueueTest {
    EnteringQueue enteringQueue;
    @BeforeEach
    void setUp() {
        enteringQueue = new EnteringQueue();

        /*
            Customer{id=1, name='NHN아카데미1', money=1000000}
            ~
            Customer{id=99, name='NHN아카데미99', money=1000000}
            1~99 고객을 생성 후 enteringQueue 대기열에 등록합니다.
         */
        for (int i = 1; i <= 99; i++) {

            Customer customer = new Customer(i, "NHN아카데미" + i, 1_000_000);
            enteringQueue.addCustomer(customer);
        }

    }

    @Test
    @DisplayName("default queue capacity = 100")
    void constructorTest_InitCapacity() throws Exception {
        // TODO#3-9 EnteringQueue.class의 capacity 필드가 100인지 검증합니다. (ReflectionUtils 사용)
        Object capacity = ReflectionUtils.tryToReadFieldValue(EnteringQueue.class, "capacity", enteringQueue).get();
        assertEquals(100, (int) capacity);
    }

    @Test
    void addCustomer() throws Exception {
        // TODO#3-10 id=100인 고객을 enteringQueue에 등록하고 검증합니다.
        Customer customer = new Customer(100, "dd", 1000);
        enteringQueue.addCustomer(customer);
        assertEquals(100, enteringQueue.getQueueSize());
    }

    @Test
    @DisplayName("queue - poll test")
    void getCustomer() {
        // TODO#3-11 enteringQueue에서 enteringQueue.getCustomer() 호출 시 반환되는 값을 검증합니다.

        assertEquals(1, enteringQueue.getCustomer().getId());
    }

    @Test
    @DisplayName("blocking queue test : queue size : 100, 101번째 customer를 추가한다면, consumer에 의해서 소비될 때까지 대기합니다.")
    void blockingTest() throws Exception {
        // TODO#3-12 producer Thread를 구현합니다.
        Thread producer = new Thread(() -> {

            // id=100, id=101 고객을 추가합니다.
            try {
                enteringQueue.addCustomer(new Customer(100, "100id", 10000));
                enteringQueue.addCustomer(new Customer(101, "101id", 10000));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        producer.start();
        // TODO#3-13 2초 대기 후 enteringQueue.getCustomer()를 호출하여 소비할 수 있도록 consumer Thread를 구현합니다.
        Thread consumer = new Thread(() -> {
            try {
                Thread.sleep(2000);
                enteringQueue.getCustomer();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        consumer.start();

        // TODO#3-14 producer 또는 consumer가 실행 중이라면 대기합니다. yield()를 이용해서 구현하세요.
        do {
            Thread.yield();
        } while (producer.isAlive() || consumer.isAlive());
        // TODO#3-15 enteringQueue의 size가 100인지 검증합니다.
        assertEquals(100, enteringQueue.getQueueSize());
    }
}