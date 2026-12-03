package com.myinsurance.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

import com.myinsurance.hibernate.entity.Client;

import org.hibernate.Transaction;

public class ClientCRUD {
    
    //1.Open a factory
    private static final SessionFactory sf= HibernateUtil.getSessionFactory();
    
    public static void main(String[] args){
      
        //CREATE NEW CLIENT
        try{
            createClient("Vicky", "Kounadi", "123456789", "vk@gmail.com", "6911111111");
        }
        finally{
            //7.Close session factory
            HibernateUtil.shutDown();
        }

    }
    
    public static void createClient(String lN, String fN, String vat, String em, String ph){
            
        //2.Open a session
        Session ses= sf.openSession();
        
        //3.Begin a transaction
        Transaction trans= ses.beginTransaction();
        
        //4.Do CRUD action - commit transaction
        try{
            Client c= new Client(lN, fN, vat, em, ph);
            
            //ses.save(c);
            ses.persist(c);
            trans.commit();
            
            System.out.println("Client created successfully");
        }
        //5.If failure throw exception - rollback transaction'
        //Hibernate only throws RuntimeExceptions
        //https://stackoverflow.com/questions/4609870/why-hibernate-changed-hibernateexception-to-unchecked-runtimeexception
        catch(RuntimeException exc){
            if (trans!= null && trans.isActive()){
                trans.rollback();
            }
            throw new RuntimeException("Something went wrong "+ exc);
        }
        //6.Close session for all cases
        finally{
            ses.close();
        }
    
    }


}


