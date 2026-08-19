package cn.edu.nuc.web.pay.controller;

import cn.edu.nuc.web.contract_fee.entity.ContractFee;
import cn.edu.nuc.web.contract_fee.service.ContractFeeService;
import cn.edu.nuc.web.pay.config.AliPayConfig;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/alipay")
public class AliPayController {

    // 支付宝沙箱网关地址
    private static final String GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private static final String FORMAT = "JSON";
    private static final String CHARSET = "UTF-8";
    // 签名方式
    private static final String SIGN_TYPE = "RSA2";

    @Autowired
    private AliPayConfig aliPayConfig;

    @Autowired
    private ContractFeeService contractFeeService;

    // 电脑网站支付：根据收费记录生成支付宝支付页面（浏览器直接访问）
    @GetMapping("/pay")
    public void pay(Long feeId, HttpServletResponse httpResponse) throws Exception {
        ContractFee fee = contractFeeService.getById(feeId);
        if (fee == null) {
            httpResponse.setContentType("text/plain;charset=" + CHARSET);
            httpResponse.getWriter().write("收费记录不存在");
            return;
        }
        if ("1".equals(fee.getPayStatus())) {
            httpResponse.setContentType("text/plain;charset=" + CHARSET);
            httpResponse.getWriter().write("该收费记录已完成支付，请勿重复支付");
            return;
        }
        AlipayClient alipayClient = new DefaultAlipayClient(GATEWAY_URL,
                aliPayConfig.getAppId(),
                aliPayConfig.getAppPrivateKey(),
                FORMAT, CHARSET,
                aliPayConfig.getAlipayPublicKey(),
                SIGN_TYPE);
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(aliPayConfig.getNotifyUrl());
        JSONObject bizContent = new JSONObject();
        // 商户订单号：收费记录id（唯一）
        bizContent.put("out_trade_no", "CF" + fee.getId());
        bizContent.put("total_amount", fee.getAmount().toString());
        bizContent.put("subject", "合同收费-" + fee.getId());
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
        request.setBizContent(bizContent.toString());
        // 支付完成后浏览器跳回前端合同列表页
        // 支付完成后跳回该收费所属的合同详情页
        request.setReturnUrl("http://localhost:8081/contractDetail/" + fee.getContractId());

        String form;
        try {
            form = alipayClient.pageExecute(request).getBody();
        } catch (AlipayApiException e) {
            e.printStackTrace();
            return;
        }
        httpResponse.setContentType("text/html;charset=" + CHARSET);
        httpResponse.getWriter().write(form);
        httpResponse.getWriter().flush();
        httpResponse.getWriter().close();
    }

    // 支付宝异步通知：验签通过后更新收费记录支付状态，必须返回 success
    @PostMapping("/notify")
    public String payNotify(HttpServletRequest request) throws Exception {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            params.put(name, request.getParameter(name));
        }

        String tradeStatus = params.get("trade_status");
        // 非成功交易直接返回 success，避免支付宝一直重试
        if (!"TRADE_SUCCESS".equals(tradeStatus) && !"TRADE_FINISHED".equals(tradeStatus)) {
            return "success";
        }

        // 验签
        String sign = params.get("sign");
        String content = AlipaySignature.getSignCheckContentV1(params);
        boolean checkSignature = AlipaySignature.rsa256CheckContent(
                content, sign, aliPayConfig.getAlipayPublicKey(), CHARSET);
        if (!checkSignature) {
            return "failure";
        }

        String outTradeNo = params.get("out_trade_no"); // 形如 CF1
        String alipayTradeNo = params.get("trade_no");
        String payTime = params.get("gmt_payment");
        String totalAmount = params.get("total_amount");

        // 解析收费记录id
        Long feeId;
        try {
            feeId = Long.valueOf(outTradeNo.replaceFirst("^CF", ""));
        } catch (NumberFormatException e) {
            return "failure";
        }
        ContractFee fee = contractFeeService.getById(feeId);
        if (fee == null) {
            return "failure";
        }
        // 金额校验：支付宝返回的金额必须和收费金额一致
        if (fee.getAmount() == null || fee.getAmount().compareTo(new BigDecimal(totalAmount)) != 0) {
            return "failure";
        }
        // 幂等：已支付直接返回 success（支付宝会重复通知）
        if ("1".equals(fee.getPayStatus())) {
            return "success";
        }

        // 更新支付状态
        ContractFee update = new ContractFee();
        update.setId(feeId);
        update.setPayStatus("1");
        update.setPayTradeNo(alipayTradeNo);
        update.setPayTime(payTime);
        contractFeeService.updateById(update);

        System.out.println("收费记录 " + feeId + " 支付成功，支付宝交易号：" + alipayTradeNo);
        return "success";
    }
}