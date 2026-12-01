package com.larkspan.erp.billing;

import java.io.IOException;
import java.io.InputStream;

import javax.annotation.PostConstruct;
import javax.ejb.Singleton;
import javax.ejb.Startup;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

/** One SqlSessionFactory for the deployment, built from mybatis-config.xml. */
@Singleton
@Startup
public class MyBatis {

    private SqlSessionFactory factory;

    @PostConstruct
    void start() {
        try (InputStream config = Resources.getResourceAsStream("mybatis-config.xml")) {
            factory = new SqlSessionFactoryBuilder().build(config);
        } catch (IOException e) {
            throw new IllegalStateException("mybatis-config.xml missing from the deployment", e);
        }
    }

    public SqlSession open() {
        return factory.openSession();
    }
}
