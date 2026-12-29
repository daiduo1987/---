package cn.digi;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

@Mapper
public interface AccountMapper extends BaseMapper<Account> {
    @Select("SELECT * FROM accounts WHERE username=#{name}")
    Account byName(String name);

    @Update("UPDATE accounts SET active_login=#{login} WHERE id=#{id}")
    int activate(@Param("id") long id, @Param("login") String login);

    @Select("SELECT COUNT(*) FROM accounts WHERE id=#{id} AND active_login=#{login}")
    int active(@Param("id") long id, @Param("login") String login);

    @Update("UPDATE accounts SET active_login=NULL WHERE id=#{id} AND active_login=#{login}")
    int logout(@Param("id") long id, @Param("login") String login);
}
