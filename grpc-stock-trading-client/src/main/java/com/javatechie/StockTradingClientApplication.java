package com.javatechie;

import com.javatechie.service.StockClientService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StockTradingClientApplication implements CommandLineRunner {

	private StockClientService stockClientService;

	public StockTradingClientApplication(StockClientService stockClientService) {
		this.stockClientService = stockClientService;
	}

	public static void main(String[] args) {
		SpringApplication.run(StockTradingClientApplication.class, args);
	}

//	@Override
//	public void run(String... args) throws Exception {
//		System.out.println("Grpc client response : "+stockClientService.getStockPrice("AAPL"));
//	}

	// Server Streaming
//	@Override
//	public void run(String... args) throws Exception {
//		System.out.println("Subscribing to stock updates for AAPL...");
//		stockClientService.subscribeStockUpdate("AAPL");
//	}

	// client streaming
//	@Override
//	public void run(String... args) throws Exception {
//		System.out.println("Subscribing to stock updates for AAPL...");
//		stockClientService.placeBulkOrder();
//	}

	//bidirectional streaming
	@Override
	public void run(String... args) throws Exception {
		System.out.println("Subscribing to stock updates for AAPL...");
		stockClientService.tradeLuveStock();
	}

}
