package cn.digi;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;

@TableName("accounts")
public class Account {
    @TableId(type = IdType.AUTO)
    public Long id;
    public String username;
    public String nickname;
    @JsonIgnore public String passwordHash;
    @JsonIgnore public String activeLogin;
}
