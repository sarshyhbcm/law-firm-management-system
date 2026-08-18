package cn.edu.nuc.web.contract_fee.service.impl;

import cn.edu.nuc.web.contract_fee.entity.ContractFee;
import cn.edu.nuc.web.contract_fee.mapper.ContractFeeMapper;
import cn.edu.nuc.web.contract_fee.service.ContractFeeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ContractFeeServiceImpl extends ServiceImpl<ContractFeeMapper, ContractFee> implements ContractFeeService {
}