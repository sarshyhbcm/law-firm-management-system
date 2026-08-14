package cn.edu.nuc.web.lawyer.mapper;

import cn.edu.nuc.web.lawyer.entity.Lawyer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 律师基础信息主表 Mapper 接口
 * </p>
 *
 * @author liuzhiwei
 * @since 2026-08-12
 */
@Mapper
public interface LawyerMapper extends BaseMapper<Lawyer> {

}
