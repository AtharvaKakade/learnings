package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.CheckoutDTO;
import com.edsom.vastralok.dto.TransactionDto;
import com.edsom.vastralok.entity.*;
import com.edsom.vastralok.enums.OrderStatus;
import com.edsom.vastralok.enums.TransactionStatus;
import com.edsom.vastralok.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl extends AbstractOrderService implements OrderService {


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
    @Value("${frontend.url}")
    String redirectURL;

    private String generateUniqueOrderId() {
        return "VLK-" + System.currentTimeMillis() + "-" + (new Random().nextInt(99999999));
    }

    @Override
    public ApiResponse<?> createCheckoutDraft(String email, CheckoutDTO checkoutDTO) {
        Optional<User> findUser = userRepository.findByEmail(email);
        if (findUser.isEmpty()) {
            return new ApiResponse<>(false, "Can't Create Order", Map.of("error", "User not found..!!"));
        }

        User user = findUser.get();
        // Fetch all CartItems based on the CartItem IDs provided in the checkoutDTO
        List<CartItem> cartItems = cartItemRepository.findAllById(checkoutDTO.getCartItemIds());

        if (cartItems.isEmpty()) {
            return new ApiResponse<>(false, "Can't Create Order", Map.of("error", "Products from not found"));
        }

        BigDecimal totalPrice = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            // Fetch the product variant for the selected size
            ProductVariant variant = productVariantRepository.findByProductAndSize(cartItem.getProduct(), cartItem.getSize());

            if (variant == null) {
                return new ApiResponse<>(false, "Can't Create Order", Map.of("error", "Product variant not found for product: " + cartItem.getProduct().getProductName() + " in size: " + cartItem.getSize()));
            }

            // Check stock availability
            if (variant.getStock() < cartItem.getQuantity()) {
                return new ApiResponse<>(false, "Can't Create Order", Map.of("error", "Insufficient stock for product: " + cartItem.getProduct().getProductName() + " in size: " + cartItem.getSize()));
            }

            variant.setStock(variant.getStock() - cartItem.getQuantity());
            productVariantRepository.save(variant);
            // Stock is available, calculate price
            BigDecimal itemPrice = cartItem.getProduct().getProductPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalPrice = totalPrice.add(itemPrice);
        }

        // All stocks are available, proceed to create OrderDraft
        OrderDraft orderDraft = new OrderDraft();
        orderDraft.setUser(user);
        orderDraft.setCartItemIds(checkoutDTO.getCartItemIds());
        orderDraft.setTotalPriceAtCheckout(totalPrice);
        orderDraft.setAddress(checkoutDTO.getDeliveryAddress());
        orderDraft.setOrdered(false);
        String uniqueId = generateUniqueOrderId();
        orderDraft.setPaymentOrderId(uniqueId);
        orderDraft.setReceiverContact(checkoutDTO.getReceiverContact());
        orderDraft.setReceiverName(checkoutDTO.getReceiverName());
        OrderDraft savedorderDraft = orderDraftRepo.save(orderDraft);


        // Create map for JSON body
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("phone", user.getPhone());
        requestMap.put("amount", totalPrice);
        requestMap.put("email", user.getEmail());
        requestMap.put("surl", redirectURL+"/myorders");
        requestMap.put("furl", redirectURL+"/myorders");
        requestMap.put("txnid", uniqueId);

        return checkoutApiCall(requestMap, uniqueId, user, totalPrice);
//        try {
//            // Convert map to JSON string
//            String jsonBody = objectMapper.writeValueAsString(requestMap);
//            RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json"));
//
//            Request request = new Request.Builder().url(serviceApi + "/service/generateKey").post(body).addHeader("clientId", serviceClientId).addHeader("Content-Type", "application/json").build();
//
//            try (Response response = client.newCall(request).execute()) {
//                if (response.isSuccessful() && response.body() != null) {
//                    String responseBody = response.body().string();
//                    System.out.println("Raw Response: " + responseBody);
//                    // Deserialize entire response as Map
//                    Map<String, Object> responseMap = objectMapper.readValue(responseBody, new TypeReference<Map<String, Object>>() {
//                    });
//
//                    // Extract body safely
//                    Object bodyObj = responseMap.get("body");
//                    if (bodyObj instanceof Map) {
//                        Map<String, Object> bodyMap = (Map<String, Object>) bodyObj;
//                        Boolean status = (Boolean) bodyMap.get("status");
//                        if (Boolean.TRUE.equals(status)) {
//                            String key = (String) bodyMap.get("key");
//                            // Continue processing
//                            System.out.println("✅ Key received: " + key);
//                            Transactions newTxn = new Transactions();
//                            newTxn.setId(uniqueId);
//                            newTxn.setStatus(TransactionStatus.PENDING);
//                            newTxn.setUser(user);
//                            newTxn.setAmount(totalPrice.toString());
//                            transactionRepo.save(newTxn);
//                            return new ApiResponse<>(true, "Order created", Map.of("key", key, "message", "keep this key in deeplink url"));
//                        } else {
//                            // Handle error
//                            System.err.println("❌ API call was not successful, status=false.");
//                            return new ApiResponse<>(false, "Something went wrong", Map.of("message", "Try after sometime"));
//                        }
//                    } else {
//                        // Handle unexpected response structure
//                        return new ApiResponse<>(false, "Something went wrong", Map.of("message", "Try after sometime"));
//                    }
//                } else {
//                    System.err.println("❌ HTTP Request failed: " + response.code() + " - " + response.message());
//                    return new ApiResponse<>(false, "Something went wrong", Map.of("message", "Try after sometime"));
//                }
//            }
//
//        } catch (Exception e) {
//            return new ApiResponse<>(false, "Something went wrong", Map.of("error", e.getLocalizedMessage()));
//        }
//
//        return new ApiResponse<>(true, "Order draft created successfully", orderDraft);
    }

    @Override
    public ApiResponse<?> myOrders(String email, int page, int pageSize) {
        Optional<User> findUser = userRepository.findByEmail(email);
        if (findUser.isEmpty()) {
            return new ApiResponse<>(false, "Can't Create Order", Map.of("error", "User not found..!!"));
        }

        User user = findUser.get();
        PageRequest pageRequest = PageRequest.of(page, pageSize, Sort.by(Sort.Order.desc("id")));
        Page<Order> myOrders = orderRepo.findByUser(user, pageRequest);
        return new ApiResponse<>(true, "Orders Fetched", Map.of("list", myOrders.getContent(), "totalElements", myOrders.getTotalElements(), "hasNext", myOrders.hasNext()));
    }


    @Override
    public ApiResponse<?> merchantsSoldItems(String email, OrderStatus status, int page, int pageSize) {
        Optional<User> findUser = userRepository.findByEmail(email);
        if (findUser.isEmpty()) {
            return new ApiResponse<>(false, "Can't Create Order", Map.of("error", "User not found..!!"));
        }
        User user = findUser.get();
        PageRequest pageRequest = PageRequest.of(page, pageSize, Sort.by(Sort.Order.desc("id")));
        Page<OrderItem> soldProducts;
        if (status == null) {
            soldProducts = orderItemRepo.findAllByMerchantIdAndOptionalStatus(user.getId(), null, pageRequest);
        } else soldProducts = orderItemRepo.findAllByMerchantIdAndOptionalStatus(user.getId(), status, pageRequest);
        return new ApiResponse<>(true, "Orders Fetched", Map.of("list", soldProducts.getContent(), "totalElements", soldProducts.getTotalElements(), "hasNext", soldProducts.hasNext()));
    }


    @Override
    public void transactionUpdate(TransactionDto transactionBody) {
        Optional<Transactions> findTxn = transactionRepo.findById(transactionBody.getTxnid());
        if (findTxn.isEmpty()) {
            return;
        }
        Transactions foundTxn = findTxn.get();
        System.out.println("txn found" + transactionBody.getTxnid());
        Optional<OrderDraft> findDraft = orderDraftRepo.findByPaymentOrderId(transactionBody.getTxnid());
        if (findDraft.isEmpty()) {
            foundTxn.setStatus(TransactionStatus.FAILED);
            transactionRepo.save(foundTxn);
            return;
        }
        System.out.println("draft found");
        OrderDraft foundDraft = findDraft.get();
        goToSwitch(transactionBody, foundTxn, foundDraft);
//        switch (transactionBody.getStatus().toLowerCase()) {
//            case "success":
//                foundTxn.setStatus(TransactionStatus.SUCCESS);
//                foundTxn.setMode(transactionBody.getMode());
//                foundTxn.setAddedon(transactionBody.getAddedon()); // LocalDateTime or String → depends on field type
//                foundTxn.setBankRefNum(transactionBody.getBankRefNum());
//                foundTxn.setError(transactionBody.getError());
//                foundTxn.setErrorMessage(transactionBody.getErrorMessage());
//                foundTxn.setNameOnCard(transactionBody.getNameOnCard());
//                foundTxn.setUpiVa(transactionBody.getUpiVa());
//                foundTxn.setCardnum(transactionBody.getCardnum());
//                foundTxn.setIssuingBank(transactionBody.getIssuingBank());
//                foundTxn.setEasepayid(transactionBody.getEasepayid());
//                foundTxn.setAmount(transactionBody.getAmount());
//                foundTxn.setNetAmountDebit(transactionBody.getNetAmountDebit());
//                transactionRepo.save(foundTxn);
//                finalizeOrder(foundDraft, foundTxn);
//                return;
//
//            case "usercancelled":
//            case "failure":
//            case "dropped":
//            case "bounced":
//                foundTxn.setStatus(TransactionStatus.FAILED);
//                foundTxn.setMode(transactionBody.getMode());
//                foundTxn.setAddedon(transactionBody.getAddedon()); // LocalDateTime or String → depends on field type
//                foundTxn.setBankRefNum(transactionBody.getBankRefNum());
//                foundTxn.setError(transactionBody.getError());
//                foundTxn.setErrorMessage(transactionBody.getErrorMessage());
//                foundTxn.setNameOnCard(transactionBody.getNameOnCard());
//                foundTxn.setUpiVa(transactionBody.getUpiVa());
//                foundTxn.setCardnum(transactionBody.getCardnum());
//                foundTxn.setIssuingBank(transactionBody.getIssuingBank());
//                foundTxn.setEasepayid(transactionBody.getEasepayid());
//                foundTxn.setAmount(transactionBody.getAmount());
//                foundTxn.setNetAmountDebit(transactionBody.getNetAmountDebit());
//                transactionRepo.save(foundTxn);
//                OrderFailed(foundDraft, foundTxn);
//                return;
//
//            default:
//                return;
//        }
    }

    private void goToSwitch(TransactionDto transactionBody, Transactions foundTxn, OrderDraft foundDraft) {
        System.out.println(transactionBody.getStatus().toLowerCase());

        switch (transactionBody.getStatus().toLowerCase()) {
            case "success":
                foundTxn.setStatus(TransactionStatus.SUCCESS);
                foundTxn.setMode(transactionBody.getMode());
                foundTxn.setAddedon(transactionBody.getAddedon()); // LocalDateTime or String → depends on field type
                foundTxn.setBankRefNum(transactionBody.getBankRefNum());
                foundTxn.setError(transactionBody.getError());
                foundTxn.setErrorMessage(transactionBody.getErrorMessage());
                foundTxn.setNameOnCard(transactionBody.getNameOnCard());
                foundTxn.setUpiVa(transactionBody.getUpiVa());
                foundTxn.setCardnum(transactionBody.getCardnum());
                foundTxn.setIssuingBank(transactionBody.getIssuingBank());
                foundTxn.setEasepayid(transactionBody.getEasepayid());
                foundTxn.setAmount(transactionBody.getAmount());
                foundTxn.setNetAmountDebit(transactionBody.getNetAmountDebit());
                transactionRepo.save(foundTxn);
                finalizeOrder(foundDraft, foundTxn);
                return;

            case "usercancelled":
            case "failure":
            case "dropped":
            case "bounced":
                System.out.println("in failure");
                foundTxn.setStatus(TransactionStatus.FAILED);
                foundTxn.setMode(transactionBody.getMode());
                foundTxn.setAddedon(transactionBody.getAddedon()); // LocalDateTime or String → depends on field type
                foundTxn.setBankRefNum(transactionBody.getBankRefNum());
                foundTxn.setError(transactionBody.getError());
                foundTxn.setErrorMessage(transactionBody.getErrorMessage());
                foundTxn.setNameOnCard(transactionBody.getNameOnCard());
                foundTxn.setUpiVa(transactionBody.getUpiVa());
                foundTxn.setCardnum(transactionBody.getCardnum());
                foundTxn.setIssuingBank(transactionBody.getIssuingBank());
                foundTxn.setEasepayid(transactionBody.getEasepayid());
                foundTxn.setAmount(transactionBody.getAmount());
                foundTxn.setNetAmountDebit(transactionBody.getNetAmountDebit());
                transactionRepo.save(foundTxn);
                orderFailed(foundDraft, foundTxn);
                return;

            default:
        }
    }

    @Override
    @Scheduled(fixedRate = 300000) // every 5 minutes
    public void transactionStatusScheduling() {
        LocalDateTime thirtyMinutesAgo = LocalDateTime.now().minusMinutes(30);
        List<Transactions> pendingList = transactionRepo.findByStatusAndCreatedAtBefore(TransactionStatus.PENDING, thirtyMinutesAgo);
        for (Transactions txn : pendingList) {
            TransactionDto transactionDto = transactionStatusApiCall(txn.getId());
            if (transactionDto != null) {
                transactionUpdate(transactionDto);
            }
        }
    }

    @Override
    public ApiResponse<?> getOrderByID(Long orderId) {
        Order order = orderRepo.findById(orderId).orElse(null);

        if (order == null) return new ApiResponse<>(false, "No order found with this ID", null);

        return new ApiResponse<>(true, "Order By Id " + orderId + " ", order);
    }


    @Override
    public ApiResponse<?> updateOrderStatus(OrderStatus status, Long id) {
        Order order = orderRepo.findById(id).orElse(null);
        if (order == null) {
            return new ApiResponse<>(false, "No order  found", null);
        }

        if (order.getStatus() == OrderStatus.Completed || order.getStatus() == OrderStatus.Delivered || order.getStatus() == OrderStatus.Cancelled || order.getStatus() == OrderStatus.Returned) {
            return new ApiResponse<>(false, "This Return request has been closed!", null);
        }

        order.setStatus(status);
        orderRepo.save(order);
        String body;

        if (status == OrderStatus.Shipped) {
            body = "Hi " + order.getUser().getFirstName() + ",\n\n" + "\t\tGood news! Your order " + order.getId() + " has been shipped and is on its way.\n\n" + "You can expect delivery soon. We'll notify you again once it's out for delivery.\n\n" + "Thank you for choosing Vastralok!\n\n" + "Best regards,\n" + "Vastralok Team";
            emailService.sendMail(order.getUser().getEmail(), "Order Status UPDATED!", body);

        } else if (status == OrderStatus.Delivered) {
            body = "Hi " + order.getUser().getFirstName() + ",\n\n" + "\t\tWe’re happy to let you know that your order " + order.getId() + " has been successfully delivered.\n\n" + "We hope you enjoy your purchase! If you have any issues or questions, feel free to reach out to our support team.\n\n" + "Thank you for shopping with us.\n\n" + "Best regards,\n" + "Vastralok Team";
            order.setDeliveredAt(LocalDateTime.now());
            orderRepo.save(order);
            emailService.sendMail(order.getUser().getEmail(), "Order Status UPDATED!", body);

        } else if (status == OrderStatus.OutForDelivery) {
            body = "Hi " + order.getUser().getFirstName() + ",\n\n" + "\t\tYour order " + order.getId() + " is out for delivery and will arrive today.\n\n" + "Please ensure someone is available to receive the package.\n\n" + "Track your delivery here: [Tracking Link]\n\n" + "Thank you for shopping with Vastralok!\n\n" + "Best regards,\n" + "Vastralok Team";
            emailService.sendMail(order.getUser().getEmail(), "Order Status UPDATED!", body);

        } else if (status == OrderStatus.Cancelled) {
            body = "Hi " + order.getUser().getFirstName() + ",\n\n" + "\t\tWe regret to inform you that your order " + order.getId() + " has been cancelled due to unforeseen circumstances.\n\n" + "If any payment was made, a refund will be processed to your original payment method within 3–5 business days. If you do not see it within that time frame, please contact our support team.\n\n" + "We sincerely apologize for the inconvenience caused.\n\n" + "Best regards,\n" + "Vastralok Team";
            emailService.sendMail(order.getUser().getEmail(), "Order Status UPDATED!", body);
        }

        return new ApiResponse<>(true, "Order status changed", null);


    }

    @Override
    public ApiResponse<?> merchantsOrders(String email, int page, int pageSize, OrderStatus status) {
        Optional<User> findUser = userRepository.findByEmail(email);
        if (findUser.isEmpty()) {
            return new ApiResponse<>(false, "Can't Create Order", Map.of("error", "User not found..!!"));
        }
        User user = findUser.get();
        PageRequest pageRequest = PageRequest.of(page, pageSize, Sort.by(Sort.Order.desc("id")));
        Page<Order> allOrders = orderRepo.findAllOrdersByMerchantId(user, status, pageRequest);
        List<Order> orders = allOrders.getContent();
        for (Order o : orders) {
            o.setOrderItems(o.getOrderItems().stream().filter(oi -> oi.getProduct().getBrand().getUser().equals(user)).collect(Collectors.toList()));
        }
        return new ApiResponse<>(true, "Orders Fetched", Map.of("list", orders, "totalElements", allOrders.getTotalElements(), "hasNext", allOrders.hasNext()));
    }

    @Override
    // Runs every day at 3:00 AM
    @Scheduled(fixedRate = 300000)
    @Transactional
    public void clearOrderedCarts() {
        cartItemRepository.deleteByIsOrderedTrue(); // method defined below
        System.out.println("Cleared ordered cart items at 3 AM");
    }


    @Override
    @Scheduled(cron = "0 */1 * * * *")
    public void clearOrderDraft() {
        System.out.println("crons----------");
        LocalDateTime cutOff = LocalDateTime.now().minusHours(3);
        orderDraftRepo.deleteOrderDraftsOlderThan(cutOff);
    }

    @Override
    @Scheduled(cron = "0 0 1 ? * MON")
    public void clearOrderDraftfalse() {
        LocalDateTime cutOff = LocalDateTime.now().minusDays(7);
        orderDraftRepo.deleteOrderDraftsOlderThanAndFalse(cutOff);
        System.out.println("crons----------");

    }
}
