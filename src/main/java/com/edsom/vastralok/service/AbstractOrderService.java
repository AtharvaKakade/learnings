package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.TransactionDto;
import com.edsom.vastralok.dto.TransactionResponseDto;
import com.edsom.vastralok.entity.*;
import com.edsom.vastralok.enums.OrderStatus;
import com.edsom.vastralok.enums.TransactionStatus;
import com.edsom.vastralok.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class AbstractOrderService {
    private final OkHttpClient client = new OkHttpClient();
    @Value("${services.clientid}")
    String serviceClientId;
    @Value("${services.api}")
    String serviceApi;

    @Autowired
    UserRepository userRepository;
    @Autowired
    OrderDraftRepo orderDraftRepo;
    @Autowired
    OrderItemRepo orderItemRepo;
    @Autowired
    CartItemRepository cartItemRepository;
    @Autowired
    ProductVariantRepository productVariantRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    OrderRepo orderRepo;
    @Autowired
    TransactionRepo transactionRepo;
    ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private SendEmailService emailService;

    protected TransactionDto transactionStatusApiCall(String txnId) {
        Request request = new Request.Builder().url(serviceApi + "/service/transaction/" + txnId).get().addHeader("clientId", serviceClientId).addHeader("Content-Type", "application/json").build();
        try (Response response = client.newCall(request).execute()) {
            if (response.body() != null) {
                String responseBody = response.body().string();

                TransactionResponseDto responseDto = objectMapper.readValue(responseBody, TransactionResponseDto.class);
                if (responseDto != null && "true".equals(responseDto.getBody().getStatus())) {
//                    transactionUpdate(responseDto.getBody().getTransaction());
                    // TODO: Save to DB or update transaction status in your system
                    System.out.println("Received transaction " + responseDto.getBody().getTransaction().getTxnid() + " with status: " + responseDto.getBody().getTransaction().getStatus() + ", amount: " + responseDto.getBody().getTransaction().getAmount());
                    return responseDto.getBody().getTransaction();
                } else if (
                        responseDto != null &&
                                "false".equals(responseDto.getBody().getStatus()) &&
                                "Transaction With Given Transaction Id Is Not Present Check The Transaction Id".equals(responseDto.getBody().getMessage())
                ) {
                    System.out.println("raw  " + responseBody);
                    // your logic here
                    TransactionDto newDto = new TransactionDto();
                    newDto.setTxnid(txnId);
                    newDto.setStatus("failure");
                    return newDto;
                }
            } else {
                System.out.println("No response body");
                return null;
            }
        } catch (Exception e) {
            System.out.println("getting error... " + e.getLocalizedMessage());
            return null;
        }
        return null;
    }

    protected ApiResponse<?> checkoutApiCall(Map<String, Object> requestMap, String uniqueId, User user, BigDecimal totalPrice) {
        Transactions newTxn = new Transactions();
        newTxn.setId(uniqueId);
        newTxn.setStatus(TransactionStatus.PENDING);
        newTxn.setUser(user);
        newTxn.setAmount(totalPrice.toString());
        transactionRepo.save(newTxn);

        try {
            // Convert map to JSON string
            String jsonBody = objectMapper.writeValueAsString(requestMap);
            RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json"));

            Request request = new Request.Builder().url(serviceApi + "/service/generateKey").post(body).addHeader("clientId", serviceClientId).addHeader("Content-Type", "application/json").build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    System.out.println("Raw Response: " + responseBody);
                    // Deserialize entire response as Map
                    Map<String, Object> responseMap = objectMapper.readValue(responseBody, new TypeReference<Map<String, Object>>() {
                    });

                    // Extract body safely
                    Object bodyObj = responseMap.get("body");
                    if (bodyObj instanceof Map) {
                        Map<String, Object> bodyMap = (Map<String, Object>) bodyObj;
                        String status = (String) bodyMap.get("status");
                        System.out.println(status);
                        if ("true".equals(status)) {
                            String key = (String) bodyMap.get("key");
                            // Continue processing
                            System.out.println("✅ Key received: " + key);
                            return new ApiResponse<>(true, "Order created", Map.of("key", key, "message", "keep this key in deeplink url"));
                        } else {
                            // Handle error
                            System.err.println("❌ API call was not successful, status=false.");
                            return new ApiResponse<>(false, "Something went wrong", Map.of("message", "Try after sometime"));
                        }
                    } else {
                        // Handle unexpected response structure
                        return new ApiResponse<>(false, "Something went wrong", Map.of("message", "Try after sometime"));
                    }
                } else {
                    System.err.println("❌ HTTP Request failed: " + response.code() + " - " + response.message());
                    return new ApiResponse<>(false, "Something went wrong", Map.of("message", "Try after sometime"));
                }
            }

        } catch (Exception e) {
            return new ApiResponse<>(false, "Something went wrong", Map.of("error", e.getLocalizedMessage()));
        }
    }

    protected void finalizeOrder(OrderDraft orderDraft, Transactions foundTxn) {

        if (orderDraft == null || orderDraft.isOrdered()) {
            return;
//            new ApiResponse<>(false, "Order draft not found or already finalized", null);
        }
        Optional<Order> findOrder = orderRepo.findByPaymentOrderId(foundTxn);
        if (findOrder.isPresent()) {
            Order order = findOrder.get();
            if (order.getStatus().equals(OrderStatus.Cancelled)) {
                List<OrderItem> orderProducts = order.getOrderItems();
                for (OrderItem item : orderProducts) {
                    ProductVariant variant = productVariantRepository.findByProductAndSize(item.getProduct(), item.getSize());
                    if (variant == null) {
                        continue;
                    }
                    if (variant.getStock() < item.getQuantity()) {
                        //Issue refund
                        System.out.println("Issue refund for this item");
                        continue;
//                        return new ApiResponse<>(false, "Can't Create Order", Map.of("error", "Insufficient stock for product: " + cartItem.getProduct().getProductName() + " in size: " + cartItem.getSize()));
                    }
                    variant.setStock(variant.getStock() - item.getQuantity());
                    productVariantRepository.save(variant);
                }
            }
            order.setStatus(OrderStatus.Pending);
            orderRepo.save(order);

            return;
        }

        // 2. Fetch the CartItems based on cartItemIds stored in draft
        List<CartItem> cartItems = cartItemRepository.findAllById(orderDraft.getCartItemIds());

        if (cartItems.isEmpty()) {
            return;
//                    new ApiResponse<>(false, "No cart items found for this order draft", null);
        }

        // 3. Fetch the Transaction for it
        Optional<Transactions> findTxn = transactionRepo.findById(orderDraft.getPaymentOrderId());
        if (findTxn.isEmpty()) {
            return;
        }

        // 5. Create new Order
        Order order = new Order();
        order.setUser(orderDraft.getUser());
        order.setTotalAmount(orderDraft.getTotalPriceAtCheckout());
        order.setAddress(orderDraft.getAddress());
        order.setStatus(OrderStatus.Pending);
        order.setReceiverName(orderDraft.getReceiverName());  // Assuming your User entity has full name
        order.setReceiverContact(orderDraft.getReceiverContact()); // Assuming phone number in User
        order.setPaymentOrderId(foundTxn); // Your logic to generate a payment/order string id

        Order createOrder = orderRepo.save(order);
        // 6. Mark cartItems as ordered
        for (CartItem cartItem : cartItems) {
            cartItem.setOrdered(true);
            cartItemRepository.save(cartItem);
            //7. creating order items
            OrderItem addItems = new OrderItem();
            addItems.setOrder(createOrder);
            addItems.setProduct(cartItem.getProduct());
            addItems.setSize(cartItem.getSize());
            addItems.setQuantity(cartItem.getQuantity());
            addItems.setPricePerProduct(cartItem.getProduct().getProductPrice());
            BigDecimal totalProductPrice = cartItem.getProduct().getProductPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            addItems.setTotalPrice(totalProductPrice);
            orderItemRepo.save(addItems);
        }

        // 8. Done, mark orderDraft as finalized
        orderDraft.setOrdered(true);
        orderDraftRepo.save(orderDraft);

        String email = orderDraft.getUser().getEmail();

        //Sending mail to user

        String body = "Your order for " + order.getOrderItems() + " is being placed successfully";
        emailService.sendMail(email, "Order Placed!", body);

    }

    protected void orderFailed(OrderDraft orderDraft, Transactions foundTxn) {
        // implementation
        Optional<Order> findOrder = orderRepo.findByPaymentOrderId(foundTxn);
        if (findOrder.isPresent()) {
            Order order = findOrder.get();
            if (order.getStatus().equals(OrderStatus.Cancelled)) {
                System.out.println("already cancelled noo need to update stock");
                return;
            }
            restoreStockForFailedOrder(orderDraft);
            order.setUser(orderDraft.getUser());
            order.setTotalAmount(orderDraft.getTotalPriceAtCheckout());
            order.setAddress(orderDraft.getAddress());
            order.setStatus(OrderStatus.Cancelled);
            order.setReceiverName(orderDraft.getReceiverName());  // Assuming your User entity has full name
            order.setReceiverContact(orderDraft.getReceiverContact()); // Assuming phone number in User
            order.setPaymentOrderId(foundTxn);
            Order createOrder = orderRepo.save(order);
            List<CartItem> cartItems = cartItemRepository.findAllById(orderDraft.getCartItemIds());

            if (cartItems.isEmpty()) {
                return;
//                    new ApiResponse<>(false, "No cart items found for this order draft", null);
            }
            // 6. Mark cartItems as ordered
            for (CartItem cartItem : cartItems) {

                //7. creating order items
                OrderItem addItems = new OrderItem();
                addItems.setOrder(createOrder);
                addItems.setProduct(cartItem.getProduct());
                addItems.setSize(cartItem.getSize());
                addItems.setQuantity(cartItem.getQuantity());
                orderItemRepo.save(addItems);
            }
            return;
        }
        restoreStockForFailedOrder(orderDraft);
        Optional<Transactions> findTxn = transactionRepo.findById(orderDraft.getPaymentOrderId());
        if (findTxn.isEmpty()) {
            return;
        }
        Order order = new Order();
        order.setUser(orderDraft.getUser());
        order.setTotalAmount(orderDraft.getTotalPriceAtCheckout());
        order.setAddress(orderDraft.getAddress());
        order.setStatus(OrderStatus.Cancelled);
        order.setReceiverName(orderDraft.getReceiverName());  // Assuming your User entity has full name
        order.setReceiverContact(orderDraft.getReceiverContact()); // Assuming phone number in User
        order.setPaymentOrderId(foundTxn);
        Order createOrder = orderRepo.save(order);
        List<CartItem> cartItems = cartItemRepository.findAllById(orderDraft.getCartItemIds());

        if (cartItems.isEmpty()) {
            return;
//                    new ApiResponse<>(false, "No cart items found for this order draft", null);
        }
        // 6. Mark cartItems as ordered
        for (CartItem cartItem : cartItems) {

            //7. creating order items
            OrderItem addItems = new OrderItem();
            addItems.setOrder(createOrder);
            addItems.setProduct(cartItem.getProduct());
            addItems.setSize(cartItem.getSize());
            addItems.setQuantity(cartItem.getQuantity());
            orderItemRepo.save(addItems);
        }

    }

    private void restoreStockForFailedOrder(OrderDraft orderDraft) {
        for (Long cartItemId : orderDraft.getCartItemIds()) {
            Optional<CartItem> optionalCartItem = cartItemRepository.findById(cartItemId);

            if (optionalCartItem.isPresent()) {
                CartItem cartItem = optionalCartItem.get();

                ProductVariant variant = productVariantRepository.findByProductAndSize(cartItem.getProduct(), cartItem.getSize());

                if (variant != null) {
                    // Restore the stock
                    variant.setStock(variant.getStock() + cartItem.getQuantity());
                    productVariantRepository.save(variant);
                }
            }
        }
    }


    //    order status changed
//    public void markOrderAsDelivered(Long orderId) {
//        Order order = orderRepo.findById(orderId)
//                .orElseThrow(() -> new RuntimeException("Order not found"));
//
//        order.setStatus(OrderStatus.Delivered);
//        order.setDeliveredAt(LocalDateTime.now());
//        orderRepo.save(order);
//    }


}
