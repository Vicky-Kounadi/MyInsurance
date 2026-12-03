package com.myinsurance.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

import com.myinsurance.hibernate.entity.Client;

import org.hibernate.Transaction;

public class ClientCRUD {
    
    //1.Open a factory
    private static final SessionFactory sf= HibernateUtil.getSessionFactory();
    
    public static void main(String[] args){
      
        try{
            //CREATE NEW CLIENT
            createClient("Kounadi", "Vicky", "123456789", "vk@gmail.com", "6911111111");
        
            //GET CLIENT
            getClient(1L);
            
            //UPDATE CLIENT
            updateClient(1L, "2297011111");
            getClient(1L);
            
            //DELETE CLIENT
            deleteClient(1L);
            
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
            
            System.out.println("Client created successfully!");
        }
        //5.If failure throw exception - rollback transaction'
        //Hibernate only throws RuntimeExceptions
        //https://stackoverflow.com/questions/4609870/why-hibernate-changed-hibernateexception-to-unchecked-runtimeexception
        catch(RuntimeException exc){
            if (trans!= null && trans.isActive()){
                trans.rollback();
            }
            throw new RuntimeException("Something went wrong in create "+ exc);
        }
        //6.Close session for all cases
        finally{
            ses.close();
        }
    
    }

    public static void getClient(Long cId){

        Session ses= sf.openSession();

        try{
            Client c= ses.get(Client.class, cId);
            
            System.out.println("Client found successfully:");
            System.out.println("ID: " + c.getClientId());
            System.out.println("First Name: " + c.getFirstName());
            System.out.println("Last Name: " + c.getLastName());
            System.out.println("VAT: " + c.getVat());
            System.out.println("Email: " + c.getEmail());
            System.out.println("Phone: " + c.getPhone());
        }
        catch(RuntimeException exc){
            throw new RuntimeException("Something went wrong in getting"+ exc);
        }
        finally{
            ses.close();
        }
    
    }
    
    public static void updateClient(Long cId, String newPhone){

        Session ses= sf.openSession();
        
        Transaction trans= ses.beginTransaction();

        try{
            Client c= ses.get(Client.class, cId);
            
            c.setPhone(newPhone);
            
            trans.commit();
            System.out.println("Client updated successfully!");
        }
        catch(RuntimeException exc){
            if (trans!= null && trans.isActive()){
                trans.rollback();
            }
            throw new RuntimeException("Something went wrong in updating"+ exc);
        }
        finally{
            ses.close();
        }
    
    }
    
    public static void deleteClient(Long cId){

        Session ses= sf.openSession();
        
        Transaction trans= ses.beginTransaction();

        try{
            Client c= ses.get(Client.class, cId);
            
            ses.remove(c);
            
            trans.commit();
            System.out.println("Client deleted successfully!");
        }
        catch(RuntimeException exc){
            if (trans!= null && trans.isActive()){
                trans.rollback();
            }
            throw new RuntimeException("Something went wrong in deleting"+ exc);
        }
        finally{
            ses.close();
        }
    
    }
    
}


