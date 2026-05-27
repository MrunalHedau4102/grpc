package com.javatechie.service;

import com.javatechie.grpc.*;
import io.grpc.ManagedChannel;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

@Service
public class StockClientService {

    private final StockTradingServiceGrpc.StockTradingServiceBlockingStub serviceBlockingStub;
    private final StockTradingServiceGrpc.StockTradingServiceStub serviceStub;

    public StockClientService(ManagedChannel channel) {
        this.serviceBlockingStub = StockTradingServiceGrpc.newBlockingStub(channel);
        this.serviceStub = StockTradingServiceGrpc.newStub(channel);
    }

    public StockResponse getStockPrice(String stockSymbol) {
        StockRequest request = StockRequest.newBuilder().setStockSymbol(stockSymbol).build();
        return serviceBlockingStub.getStockPrice(request);
    }

    public void subscribeStockUpdate(String stockSymbol){
        StockRequest request = StockRequest.newBuilder().setStockSymbol(stockSymbol).build();
        serviceStub.subscribeStockPrice(request, new StreamObserver<StockResponse>() {
            @Override
            public void onNext(StockResponse value) {
                System.out.println("Received stock update: " + value.getStockSymbol() + " - Price: " + value.getPrice() + " at " + value.getTimestamp());
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Error receiving stock updates: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Stock updates stream completed.");
            }
        });
    }
    public void placeBulkOrder(){
        StreamObserver<OrderSummary> responseObserver = new StreamObserver<OrderSummary>() {
            @Override
            public void onNext(OrderSummary value) {
                System.out.println("Received order summary: Total Orders: " + value.getTotalOrders() + " - Total Amount: " + value.getTotalAmount() + " - Success Count: " + value.getSuccessfulOrders());
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Error receiving order summary: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Bulk order stream completed.");
            }
        };
        StreamObserver<StockOrder> requestObserver = serviceStub.bulkStockOrder(responseObserver);
        serviceStub.bulkStockOrder(responseObserver);
        //send multiple stream of requests
        try {
            requestObserver.onNext(StockOrder.newBuilder().setOrderId("order1").setStockSymbol("AAPL").setOrderType("BUY").setQuantity(10).setPrice(150.0).build());
            requestObserver.onNext(StockOrder.newBuilder().setOrderId("order2").setStockSymbol("GOOGL").setOrderType("SELL").setQuantity(5).setPrice(2800.0).build());
            requestObserver.onNext(StockOrder.newBuilder().setOrderId("order3").setStockSymbol("AMZN").setOrderType("BUY").setQuantity(2).setPrice(3400.0).build());
            requestObserver.onCompleted();
        } catch (Exception e) {
            requestObserver.onError(e);
        }
    }

    //bidirectional streaming
    public void tradeLuveStock() throws InterruptedException {
        StreamObserver<StockOrder> responseObserver = serviceStub.liveStockTrading(new StreamObserver<>() {
            @Override
            public void onNext(TradeStatusUpdate value) {
                System.out.println("Received stock update: "+ value);
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Error in live trading: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Live trading stream completed.");
            }
        });
        for(int i=0;i<10;i++){
            StockOrder stockOrder = StockOrder.newBuilder()
                    .setOrderId("order"+i)
                    .setStockSymbol("AAPL")
                    .setOrderType(i%2==0?"BUY":"SELL")
                    .setQuantity(10+i)
                    .setPrice(150.0+i)
                    .build();
            responseObserver.onNext(stockOrder);
            Thread.sleep(500);
        }
        responseObserver.onCompleted();
    }
}
