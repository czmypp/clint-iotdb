
package com.amc.common.iotdb.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Data
@Slf4j
@Configuration
@ConfigurationProperties(prefix = "spring.iotdb")
public class IotDbProperties {

	/**
	 * ip
	 */
	private String ip;

	/**
	 * 是否启用
	 */
	private Boolean condition=Boolean.TRUE;

	/**
	 * 端口
	 */
	private Integer port;

	/**
	 * 数据库名称
	 */
	private String database;

	/**
	 * 是否开启集群
	 */
	private Boolean colonyEnable=Boolean.FALSE;

	/**
	 *集群地址
	 */
	private List<String> nodeUrls;

	/**
	 * 用户名
	 */
	private String user;

	/**
	 * 密码
	 */
	private String password;

	/**
	 * 获取数据长度
	 */
	private Integer fetchSize;

	/**
	 * 入库数据长度
	 */
	private Integer saveSize;

}
