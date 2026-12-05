package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*") //* means all origin allowed cross (frontend aur backend ka address alag alag hota hai to humlog ko usko join karna padta hai to iske liye cross origin ka use karna padta hai).
public class UserController
{
    @Autowired //spring automatically object create karta hai
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionsRepo transactionsRepo;
    @PostMapping("/register") //post method using and endpoint register
    public String register(@RequestBody User user)
    {
        userRepo.save(user); //used to store user's registration details into the database
        return "Successfully Registered!";
    }
    @PostMapping("/login")
    public String login(@RequestBody LoginDto u) //public: method ko access karne ki permission deta hai, string login:login method hai jo string response return karta hai, @RequestBody LoginDto u:frontend se aane wala login ka data receive karta hai.
    {
        User user = userRepo.findByUsername(u.getUsername()); //userRepo database ke sath communicate karta hai, findByUsername database mein username search karta hai,
        if(user == null)
        {
            return "User not found!";
        }
        if(!u.getPassword().equals(user.getPassword()))
        {
            return "Incorrect password!";
        }
        if(!u.getRole().equals(user.getRole()))
        {
            return "Incorrect role!";
        }
        return String.valueOf(user.getId()); //user.getId(): database se user ki id fetch karta hai
    }
    @GetMapping("/get-details/{id}") //fetches user details from database using the id
    public DisplayDto display(@PathVariable int id) //agar get use kiya toh pathvariable aayega
    {
        User user = userRepo.findById(id)
        .orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername()); //.setUsername: username ko DTO object mein set karta hai ,user.getUsername(): database se username fetch karta hai
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("User not found"));

        if(obj.getKey().equalsIgnoreCase("name"))
        {
            if(user.getName().equalsIgnoreCase(obj.getValue()))  return "Name Cannot be Same";
            user.setName(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase("password"))
        {
            if(user.getPassword().equals(obj.getValue())) return "Password Cannot be same";
            user.setPassword(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase("email"))
        {
            if(user.getEmail().equalsIgnoreCase(obj.getValue())) return "Email Cannot be same";

            User user2 = userRepo.findByEmail(obj.getValue());
            if(user2 != null)
            {
                return "Email Already Exists";
            }
            user.setEmail(obj.getValue());
        }
        else
        {
            return "Invalid key";
        }
        userRepo.save(user);
        return "Update Completed Successfully";
    }
    @GetMapping("/users")
    public List<User> getAllusers(@RequestParam String sortBy ,@RequestParam String order)
    {
        Sort sort;
        if(order.equals("desc"))
        {
            sort = Sort.by(sortBy).descending();
        }
        else
        {
            sort = Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }
    @GetMapping("/users/{keyword}")
    public List<User> searchUser(@PathVariable String keyword)
    {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }

    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user ,@PathVariable int adminId)
    {
        userRepo.save(user);
        History h1 = new History();
        h1.setDescription("Admin "+adminId+" created user "+user.getUsername());
        historyRepo.save(h1);

        Transactions t = new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs." +user.getBalance()+ "Deposited Successfully");
        t.setUserId(user.getId());
        transactionsRepo.save(t);

        return "User created Successfully";
    }
    @GetMapping("/histories")
    public List<History> getHistory()
    {
        return historyRepo.findAll();
    }

    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId ,@PathVariable int adminId)
    {
        User user = userRepo.findById(userId)
                .orElseThrow(()->new RuntimeException("user not found"));
        if(user.getBalance()>0)
        {
            return "Please empty account to delete";
        }
        History h1 = new History();
        h1.setDescription("Admin "+adminId+" deleted user "+user.getUsername());
        historyRepo.save(h1);
        userRepo.delete(user);
        return "User deleted Successfully";
    }
}
