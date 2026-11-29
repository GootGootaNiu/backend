package com.delta.rent.controller;

import com.delta.rent.annotation.RequireRole;
import com.delta.rent.common.PageResult;
import com.delta.rent.common.Result;
import com.delta.rent.common.UserContext;
import com.delta.rent.dto.PageQueryDTO;
import com.delta.rent.dto.RechargeDTO;
import com.delta.rent.dto.WithdrawDTO;
import com.delta.rent.entity.RechargeEntity;
import com.delta.rent.entity.UserAccountEntity;
import com.delta.rent.enums.UserRole;
import com.delta.rent.service.AlipayService;
import com.delta.rent.service.WalletService;
import com.delta.rent.vo.WalletFlowVO;
import com.delta.rent.vo.WalletVO;
import com.delta.rent.vo.WithdrawVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 钱包接口：余额、流水、提现。
 */
@Api(tags = "04-钱包")
@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    /** 钱包服务 */
    @Resource
    private WalletService walletService;

    /** 支付宝服务 */
    @Resource
    private AlipayService alipayService;

    /**
     * 查询我的钱包。
     *
     * @return 钱包信息
     */
    @ApiOperation("我的钱包")
    @GetMapping
    public Result<WalletVO> wallet() {
        return Result.ok(walletService.getWallet(UserContext.requireUserId()));
    }

    /**
     * 我的资金流水。
     *
     * @param query 分页参数
     * @return 流水分页
     */
    @ApiOperation("资金流水")
    @GetMapping("/flows")
    public Result<PageResult<WalletFlowVO>> flows(PageQueryDTO query) {
        return Result.ok(walletService.flows(UserContext.requireUserId(), query));
    }

    /**
     * 申请提现。
     *
     * @param dto 提现参数
     * @return 提现申请
     */
    @ApiOperation("申请提现")
    @RequireRole({UserRole.BUYER, UserRole.SUPPLIER})
    @PostMapping("/withdraw")
    public Result<WithdrawVO> withdraw(@Valid @RequestBody WithdrawDTO dto) {
        return Result.ok(walletService.withdraw(UserContext.requireUserId(), dto));
    }

    /**
     * 我的提现记录。
     *
     * @param query 分页参数
     * @return 提现分页
     */
    @ApiOperation("我的提现记录")
    @GetMapping("/withdraws")
    public Result<PageResult<WithdrawVO>> withdraws(PageQueryDTO query) {
        return Result.ok(walletService.myWithdraws(UserContext.requireUserId(), query));
    }

    /**
     * 模拟充值。
     *
     * @param dto 充值参数
     * @return 充值记录
     */
    @ApiOperation("充值")
    @RequireRole({UserRole.BUYER, UserRole.SUPPLIER})
    @PostMapping("/recharge")
    public Result<RechargeEntity> recharge(@Valid @RequestBody RechargeDTO dto) {
        return Result.ok(walletService.recharge(UserContext.requireUserId(), dto));
    }

    /**
     * 充值记录。
     *
     * @param query 分页
     * @return 分页
     */
    @ApiOperation("充值记录")
    @GetMapping("/recharges")
    public Result<PageResult<RechargeEntity>> recharges(PageQueryDTO query) {
        return Result.ok(walletService.recharges(UserContext.requireUserId(), query));
    }

    /**
     * 我的收款账户。
     *
     * @return 列表
     */
    @ApiOperation("收款账户")
    @GetMapping("/accounts")
    public Result<List<UserAccountEntity>> accounts() {
        return Result.ok(walletService.accounts(UserContext.requireUserId()));
    }

    /**
     * 新增/编辑收款账户。
     *
     * @param account 账户
     * @return 账户
     */
    @ApiOperation("保存收款账户")
    @PostMapping("/accounts")
    public Result<UserAccountEntity> saveAccount(@RequestBody UserAccountEntity account) {
        return Result.ok(walletService.saveAccount(UserContext.requireUserId(), account));
    }

    /**
     * 编辑收款账户。
     *
     * @param id      账户 ID
     * @param account 账户
     * @return 账户
     */
    @ApiOperation("编辑收款账户")
    @PutMapping("/accounts/{id}")
    public Result<UserAccountEntity> updateAccount(@PathVariable Long id, @RequestBody UserAccountEntity account) {
        account.setId(id);
        return Result.ok(walletService.saveAccount(UserContext.requireUserId(), account));
    }

    /**
     * 删除收款账户。
     *
     * @param id 账户 ID
     * @return 操作结果
     */
    @ApiOperation("删除收款账户")
    @PostMapping("/accounts/{id}/delete")
    public Result<Void> deleteAccount(@PathVariable Long id) {
        walletService.deleteAccount(UserContext.requireUserId(), id);
        return Result.ok();
    }

    /**
     * 创建支付宝沙箱充值单。
     *
     * @param dto 充值参数
     * @return 充值单（含 payUrl）
     */
    @ApiOperation("支付宝沙箱充值")
    @RequireRole({UserRole.BUYER, UserRole.SUPPLIER})
    @PostMapping("/alipay/create")
    public Result<RechargeEntity> createAlipay(@Valid @RequestBody RechargeDTO dto) {
        return Result.ok(walletService.createAlipayRecharge(UserContext.requireUserId(), dto));
    }

    /**
     * 支付宝异步通知（支付宝服务器调用，不带登录 token）。
     *
     * @param params 通知参数
     * @return success/fail
     */
    @ApiOperation("支付宝异步通知")
    @PostMapping("/alipay/notify")
    public String alipayNotify(@RequestParam Map<String, String> params) {
        return walletService.handleAlipayNotify(params) ? "success" : "fail";
    }

    /**
     * 支付宝同步返回页。
     *
     * @param outTradeNo 充值单号
     * @param response   响应
     */
    @ApiOperation("支付宝同步返回")
    @GetMapping("/alipay/return")
    public void alipayReturn(@RequestParam(required = false) String out_trade_no,
                             HttpServletResponse response) throws java.io.IOException {
        String target = alipayService.getReturnUrl();
        target = target + (target.contains("?") ? "&" : "?") + "out_trade_no="
                + (out_trade_no == null ? "" : out_trade_no);
        response.sendRedirect(target);
    }
}
