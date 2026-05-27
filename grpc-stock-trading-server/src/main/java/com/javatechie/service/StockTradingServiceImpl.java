package com.javatechie.service;


import com.javatechie.entity.Stock;
import com.javatechie.grpc.*;
import com.javatechie.repository.StockRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.sql.Time;
import java.time.Instant;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@GrpcService
public class StockTradingServiceImpl extends StockTradingServiceGrpc.StockTradingServiceImplBase {


    private final StockRepository stockRepository;

    public StockTradingServiceImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public void getStockPrice(StockRequest request,
                              StreamObserver<StockResponse> responseObserver) {

        //stockName -> DB -> map response -> return

        String stockSymbol = request.getStockSymbol();
        Stock stockEntity = stockRepository.findByStockSymbol(stockSymbol);

        StockResponse stockResponse = StockResponse.newBuilder()
                .setStockSymbol(stockEntity.getStockSymbol())
                .setPrice(stockEntity.getPrice())
                .setTimestamp(stockEntity.getLastUpdated().toString())
                .build();

        responseObserver.onNext(stockResponse);
        responseObserver.onCompleted();

    }

    @Override
    public void subscribeStockPrice(StockRequest request, StreamObserver<StockResponse> responseObserver) {
        String symbol = request.getStockSymbol();
        try {
            for (int i = 0; i < 10; i++) {
                StockResponse stockResponse = StockResponse.newBuilder()
                        .setStockSymbol(symbol)
                        .setPrice(new Random().nextDouble(200))
                        .setTimestamp(Instant.now().toString())
                        .build();
                responseObserver.onNext(stockResponse);
                TimeUnit.SECONDS.sleep(1);
                responseObserver.onCompleted();
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    @Override
    public StreamObserver<StockOrder> bulkStockOrder(StreamObserver<OrderSummary> responseObserver) {
        return new StreamObserver<StockOrder>() {
            private int totalOrders=0;
            private double totalAmount=0;
            private int successCount=0;
            @Override
            public void onNext(StockOrder value) {
                totalOrders++;
                totalAmount+= value.getPrice()*value.getQuantity();
                successCount++;
                System.out.println("Received order: " + value.getStockSymbol() + " - Quantity: " + value.getQuantity() + " at Price: " + value.getPrice());
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Error receiving stock orders: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                OrderSummary summary = OrderSummary.newBuilder()
                        .setTotalOrders(totalOrders)
                        .setTotalAmount(totalAmount)
                        .setSuccessfulOrders(successCount)
                        .build();
                responseObserver.onNext(summary);
                responseObserver.onCompleted();
            }
        };
    }

    @Override
    public StreamObserver<StockOrder> liveStockTrading(StreamObserver<TradeStatusUpdate> responseObserver) {
        return new StreamObserver<StockOrder>() {
            @Override
            public void onNext(StockOrder value) {
                System.out.println("Received live order: " + value.getStockSymbol() + " - Quantity: " + value.getQuantity() + " at Price: " + value.getPrice());
                String status = "Executed";
                String message= "Order Placed";
                if(value.getQuantity()<=0){
                    status = "FAILED";
                    message="Invalid Quantity";
                }
                TradeStatusUpdate update = TradeStatusUpdate.newBuilder()
                        .setOrderId(value.getOrderId())
                        .setStatus(status)
                        .setTimestamp(Instant.now().toString())
                        .setMessage(message)
                        .build();
                responseObserver.onNext(update);
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Error in live stock trading: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Live stock trading stream completed.");
                responseObserver.onCompleted();
            }
        };
    }
}
