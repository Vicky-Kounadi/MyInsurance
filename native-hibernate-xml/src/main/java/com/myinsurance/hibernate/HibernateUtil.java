package com.myinsurance.hibernate;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
//https://www.geeksforgeeks.org/java/hibernate-example-using-xml-in-eclipse/
//https://github.com/ZamirOsmenaj/hibernate-learning-lab/blob/main/hbm-xml-edition/src/main/java/com/corp/learning/hibernate/util/HibernateUtil.java

public class HibernateUtil {
    private static final SessionFactory sessionFactory= buildSessionFactory();
    
    //we dont want to create objs of it with new HibernateUtil()
    private HibernateUtil() {
    }
    
    private static SessionFactory buildSessionFactory(){
        try{
            return new Configuration()
                //.configure("hibernate.cfg.xml") 
                .configure()    //looks for default file with "hibernate.cfg.xml" name
                .buildSessionFactory();
        }
        catch(Throwable exc) {
            System.err.println("SessionFactory creation failed" + exc);
            throw new ExceptionInInitializerError(exc);
        }
    }
    
    public static SessionFactory getSessionFactory(){
        return sessionFactory;
    }
    
    public static void shutDown(){
        getSessionFactory().close();
    }
}
