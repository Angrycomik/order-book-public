package com.ab.tradingengine.cucumber;

import com.ab.tradingengine.TradingEngineApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

@CucumberContextConfiguration
@SpringBootTest(classes = TradingEngineApplication.class)
public class CucumberConfiguration {
}