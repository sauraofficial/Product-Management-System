package com.example.demo.dao;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.stereotype.Repository;
import com.example.demo.model.Product;

@Repository
public class ProductDAO {

    @Autowired
    private JdbcTemplate jdbc;

    public void insertProduct(Product p) {
        String sql = "INSERT INTO product (pid, pname, price, quantity) VALUES (?, ?, ?, ?)";
        jdbc.update(sql, p.getPid(), p.getPname(), p.getPrice(), p.getQuantity());
    }

    public List<Product> getAllProducts() {
        String sql = "SELECT * FROM product ORDER BY pid";
        return jdbc.query(sql, new BeanPropertyRowMapper<>(Product.class));
    }

    public Product getProductById(int pid) {
        String sql = "SELECT * FROM product WHERE pid=?";
        List<Product> list = jdbc.query(sql,
                new BeanPropertyRowMapper<>(Product.class), pid);
        return list.isEmpty() ? null : list.get(0);
    }

    public int updateProduct(Product p) {
        String sql = "UPDATE product SET pname=?, price=?, quantity=? WHERE pid=?";
        return jdbc.update(sql, p.getPname(), p.getPrice(), p.getQuantity(), p.getPid());
    }

    public int deleteProduct(int pid) {
        String sql = "DELETE FROM product WHERE pid=?";
        return jdbc.update(sql, pid);
    }
}
