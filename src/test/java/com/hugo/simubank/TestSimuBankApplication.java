package com.hugo.simubank;

import org.springframework.boot.SpringApplication;

public class TestSimuBankApplication {

    public static void main(String[] args) {
        SpringApplication.from(SimuBankApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
