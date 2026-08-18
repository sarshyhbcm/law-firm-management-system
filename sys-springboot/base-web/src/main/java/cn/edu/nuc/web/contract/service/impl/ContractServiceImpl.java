package cn.edu.nuc.web.contract.service.impl;

import cn.edu.nuc.web.contract.entity.Contract;
import cn.edu.nuc.web.contract.mapper.ContractMapper;
import cn.edu.nuc.web.contract.service.ContractService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ContractServiceImpl extends ServiceImpl<ContractMapper, Contract> implements ContractService {

}