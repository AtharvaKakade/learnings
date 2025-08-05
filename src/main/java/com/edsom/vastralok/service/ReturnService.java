package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.RefundTransactionDto;
import com.edsom.vastralok.dto.ReturnItemsListDTO;
import com.edsom.vastralok.entity.*;
import com.edsom.vastralok.enums.OrderStatus;
import com.edsom.vastralok.enums.ReturnStatus;
import com.edsom.vastralok.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ReturnService extends AbstractReturnService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    OrderRepo orderRepo;

    @Autowired
    OrderItemRepo orderItemRepo;

    @Autowired
    ReturnRepository returnRepository;

    @Autowired
    SendEmailService emailService;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    RefundTransactionRepository refundTransactionRepository;


    public ApiResponse<?> initiateReturn(List<ReturnItemsListDTO> orderItems, Long orderId, String email) {
        Map<String, List<Long>> merchantList = new HashMap<>();
        User user = userRepository.findByEmail(email)
                .orElse(null);
        if (user == null) {
            return new ApiResponse<>(false, "User not found", null);
        }
        System.out.println(user.getEmail());

        for (ReturnItemsListDTO orderItemId : orderItems) {
//            System.out.println(orderItemId.getOrderId());
            System.out.println(orderItemId.getOrderItemId());

            Order order = orderRepo.findByIdAndUser(orderId, user)
                    .orElse(null);

            if (order == null || !order.getStatus().equals(OrderStatus.Delivered)) {
                return new ApiResponse<>(false, "Order is not eligible for return", null);
            }
            OrderItem orderItem = orderItemRepo.findByIdAndOrder(orderItemId.getOrderItemId(), order);
            if (orderItem == null) {
                return new ApiResponse<>(false, "Order item not found", null);
            }

            // Fetch total quantity already returned for this order item
            Integer alreadyReturnedQty = returnRepository
                    .findTotalReturnedQuantityByOrderAndProduct(order, orderItem.getProduct()); // You'll create this method

            int originalQty = orderItem.getQuantity();
            int newRequestQty = orderItemId.getQuantity();
            int totalAfterThisRequest = (alreadyReturnedQty != null ? alreadyReturnedQty : 0) + newRequestQty;

            if (newRequestQty <= 0) {
                return new ApiResponse<>(false, "Return quantity must be greater than 0.", null);
            }

            if (totalAfterThisRequest > originalQty) {
                return new ApiResponse<>(false, "Return quantity exceeds the ordered quantity. Already returned: " +
                        (alreadyReturnedQty != null ? alreadyReturnedQty : 0), null);
            }

            String merchantEmail = orderItem.getProduct().getBrand().getUser().getEmail();
            Long productId = orderItem.getProduct().getProductId();

            if (!merchantList.containsKey(merchantEmail)) {
                merchantList.put(merchantEmail, new ArrayList<>());
            }
            merchantList.get(merchantEmail).add(productId);

            BigDecimal refundAmount = orderItem.getPricePerProduct().multiply(BigDecimal.valueOf(orderItemId.getQuantity()));
            ReturnRequest returnReq = new ReturnRequest();
            returnReq.setOrder(order);
            returnReq.setProduct(orderItem.getProduct());
            returnReq.setQuantity(orderItemId.getQuantity());
            returnReq.setRefundAmount(refundAmount);
            returnReq.setRefundStatus(ReturnStatus.Pending);
            returnRepository.save(returnReq);
            String body = "Hi Merchant" + "\n\n" +
                    "\t\t Return has been initiated for product  " + returnReq.getProduct().getProductName() + " by the user " + email + ".\n\n" +
                    "Please fulfill the customers request ASAP..!! \n\n" +
                    "Best regards, \n" +
                    "Vastralok team";
            emailService.sendMail(merchantEmail, "Order RETURN INITIATED!", body);
        }

        return new ApiResponse<>(true, "Refund Request Recorded..", null);
    }

    public ApiResponse<?> returnListForMerchant(String email, int page, int pageSize, ReturnStatus status) {

        User merchant = userRepository.findByEmail(email)
                .orElse(null);

        if (merchant == null) {
            return new ApiResponse<>(false, "Merchant not found", null);
        }

        PageRequest pageRequest = PageRequest.of(page, pageSize);
        Page<ReturnRequest> returnRequests;
        if (status == null) {
            returnRequests = returnRepository.findAllByMerchant(merchant, pageRequest);
        } else returnRequests = returnRepository.findAllByMerchant(merchant, status, pageRequest);

        Map<String, Object> response = new HashMap<>();
        response.put("list", returnRequests.getContent());
        response.put("totalElements", returnRequests.getTotalElements());
        response.put("hasNext", returnRequests.hasNext());

        return new ApiResponse<>(true, "Return requests:", response);

    }

    public ApiResponse<?> updateReturnStatus(ReturnStatus status, Long id) {
        ReturnRequest returnRequest = returnRepository.findById(id)
                .orElse(null);
        if (returnRequest == null) {
            return new ApiResponse<>(false, "No return request found", null);
        }

        if (returnRequest.getRefundStatus()
                == ReturnStatus.Completed || returnRequest.getRefundStatus() == ReturnStatus.Rejected) {
            return new ApiResponse<>(false, "This Return request has been closed!", null);
        }

        returnRequest.setRefundStatus(status);
        String body;

        if (status == ReturnStatus.Approved) {
            String paymentId = returnRequest.getOrder().getPaymentOrderId().getId();
            RefundTransactionDto dto = initiateTransactionReturn(paymentId, returnRequest.getRefundAmount());
            if (dto == null) {
                return new ApiResponse<>(false, "Refund amount failed", null);
            }

            RefundTransaction refundTransaction = new RefundTransaction();
            refundTransaction.setRefundId(dto.getRefundId());
            refundTransaction.setCfPaymentId(dto.getCfPaymentId());
            refundTransaction.setCfRefundId(dto.getCfRefundId());
            refundTransaction.setChargesCurrency(dto.getChargesCurrency());
            refundTransaction.setRefundAmount(dto.getRefundAmount());
            refundTransaction.setRefundArn(dto.getRefundArn());
            refundTransaction.setRefundCharge(dto.getRefundCharge());
            refundTransaction.setRefundCurrency(dto.getRefundCurrency());
            refundTransaction.setRefundMode(dto.getRefundMode());
            refundTransaction.setRefundNote(dto.getRefundNote());
            refundTransaction.setRefundStatus(dto.getRefundStatus());
            refundTransaction.setRefundType(dto.getRefundType());
            refundTransaction.setStatusDescription(dto.getStatusDescription());
            refundTransaction.setOriginalTransaction(returnRequest.getOrder().getPaymentOrderId());
            refundTransaction.setReturnRequest(returnRequest);
            RefundTransaction newRefund = refundTransactionRepository.save(refundTransaction);
            returnRequest.setRefunds(newRefund);

            body = "Hi " + returnRequest.getOrder().getUser().getFirstName() + ",\n\n" +
                    "\t\tGood news! Your return request for product " + returnRequest.getProduct().getProductName() + " has been *Approved*.\n\n" +
                    "Your refund is Initiated. You will receive your total refund of rupees " + returnRequest.getRefundAmount() + "\n" +
                    "This amount will refund to the original mode of Payment.\n\n" +
                    "Your refund or replacement has been processed. If you don’t see it within 3–5 business days, please contact our support team.\n\n" +
                    "Thank you for shopping with us.\n\n" +
                    "Best regards,\n" +
                    "Vastralok Team";


//        } else if (status == ReturnStatus.Completed) {
//            body = "Hi " + returnRequest.getOrder().getUser().getFirstName() + ",\n\n" +
//                    "\t\tWe have successfully completed your return request for product " + returnRequest.getProduct().getProductName() + ".\n\n" +
//                    "Your refund or replacement has been Completed. \n\n" +
//                    "We appreciate your cooperation.\n\n" +
//                    "Best regards,\n" +
//                    "Vastralok Team";
//
//
//        }
        } else {
            body = "Hi " + returnRequest.getOrder().getUser().getFirstName() + ",\n\n" +
                    "\t\tWe regret to inform you that your return request for product " + returnRequest.getProduct().getProductName() + " has been *Rejected* after evaluation.\n\n" +
                    "Common reasons include ineligible product condition or request beyond the return window.\n" +
                    "For more information, please contact our support team.\n\n" +
                    "Thank you for understanding.\n\n" +
                    "Best regards,\n" +
                    "Vastralok Team";

        }

        returnRepository.save(returnRequest);
        emailService.sendMail(returnRequest.getOrder().getUser().getEmail(), "Return Status UPDATED!", body);
        return new ApiResponse<>(true, "Return status changed", null);


    }

    public ApiResponse<?> getPendingReturnRequests() {
        List<ReturnRequest> pendingRequests = returnRepository.findByReturnStatus(ReturnStatus.Pending);
        return new ApiResponse<>(true, "Pending Requests", pendingRequests);
    }

    public ApiResponse<?> getRequestById(Long id) {
        ReturnRequest returnRequest = returnRepository.findById(id)
                .orElse(null);
        User user = returnRequest.getOrder().getUser();
        Map<Object, Object> response = new HashMap<>();
        response.put("returnRequest", returnRequest);
        response.put("user", user);
        if (returnRequest == null) {
            return new ApiResponse<>(false, "No return request found", null);
        }
        return new ApiResponse<>(true, "Requests", response);
    }

    public void changeReturnStatus(RefundTransactionDto dto) {
        Optional<RefundTransaction> findRefund = refundTransactionRepository.findById(dto.getRefundId());
        if (findRefund.isPresent()) {
            RefundTransaction refundTransaction = findRefund.get();
            refundTransaction.setRefundStatus(dto.getRefundStatus());
            refundTransaction.setStatusDescription(dto.getStatusDescription());
            if ("SUCCESS".equals(dto.getRefundStatus())) {
                refundTransaction.setRefundArn(dto.getRefundArn());
                OffsetDateTime offsetDateTime = OffsetDateTime.parse(dto.getProcessedAt()); // parses successfully
                LocalDateTime processedAt = offsetDateTime.toLocalDateTime();
                refundTransaction.setProcessedAt(processedAt);
                ReturnRequest returnRequest = refundTransaction.getReturnRequest();
                returnRequest.setReturnStatus(ReturnStatus.Completed);
                returnRequest.setUpdatedAt(LocalDateTime.now());
                returnRepository.save(returnRequest);
            }
            refundTransaction.setUpdatedAt(LocalDateTime.now());
            refundTransactionRepository.save(refundTransaction);
        }
    }

}
