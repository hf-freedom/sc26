package com.example.aftersales.service;

import com.example.aftersales.entity.Refund;
import com.example.aftersales.entity.WalletFlow;
import com.example.aftersales.repository.WalletFlowRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class WalletFlowService {

    @Autowired
    private WalletFlowRepository walletFlowRepository;

    @Transactional(readOnly = true)
    public List<WalletFlow> getFlowsByUserId(String userId) {
        return walletFlowRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }

    @Transactional
    public WalletFlow recordRefundFlow(Refund refund) {
        WalletFlow flow = new WalletFlow();
        flow.setUserId(refund.getUserId());
        flow.setFlowType("退款");
        flow.setDirection("IN");
        flow.setAmount(refund.getAmount());
        flow.setBalance(BigDecimal.ZERO);
        flow.setOrderNo(refund.getOrderNo());
        flow.setAfterSaleNo(refund.getAfterSaleNo());
        flow.setRefundNo(refund.getRefundNo());
        flow.setRemark("售后退款: " + refund.getRefundNo());

        WalletFlow saved = walletFlowRepository.save(flow);
        log.info("Wallet flow recorded: refund={}", refund.getRefundNo());
        return saved;
    }

    @Transactional
    public WalletFlow recordPaymentFlow(String userId, String orderNo, BigDecimal amount) {
        WalletFlow flow = new WalletFlow();
        flow.setUserId(userId);
        flow.setFlowType("支付");
        flow.setDirection("OUT");
        flow.setAmount(amount);
        flow.setBalance(BigDecimal.ZERO);
        flow.setOrderNo(orderNo);
        flow.setRemark("订单支付: " + orderNo);

        WalletFlow saved = walletFlowRepository.save(flow);
        log.info("Wallet flow recorded: payment={}", orderNo);
        return saved;
    }

    @Transactional
    public WalletFlow recordCommissionFlow(String salesPersonId, String commissionNo, BigDecimal amount) {
        WalletFlow flow = new WalletFlow();
        flow.setUserId(salesPersonId);
        flow.setFlowType("佣金");
        flow.setDirection("IN");
        flow.setAmount(amount);
        flow.setBalance(BigDecimal.ZERO);
        flow.setRemark("佣金结算: " + commissionNo);

        WalletFlow saved = walletFlowRepository.save(flow);
        log.info("Wallet flow recorded: commission={}", commissionNo);
        return saved;
    }

    @Transactional
    public WalletFlow recordCommissionReversalFlow(String salesPersonId, String reversalNo, BigDecimal amount) {
        WalletFlow flow = new WalletFlow();
        flow.setUserId(salesPersonId);
        flow.setFlowType("佣金冲回");
        flow.setDirection("OUT");
        flow.setAmount(amount);
        flow.setBalance(BigDecimal.ZERO);
        flow.setRemark("佣金冲回: " + reversalNo);

        WalletFlow saved = walletFlowRepository.save(flow);
        log.info("Wallet flow recorded: commission reversal={}", reversalNo);
        return saved;
    }
}
