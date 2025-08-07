package com.rulearning.gadget_plus;

import com.rulearning.gadget_plus.entities.BillEntity;
import com.rulearning.gadget_plus.entities.OrderEntity;
import com.rulearning.gadget_plus.entities.ProductEntity;
import com.rulearning.gadget_plus.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

@SpringBootApplication
public class GadgetPlusApplication implements CommandLineRunner {

	@Autowired
	private OrderRepository orderRepository;
	@Autowired
	private BillRepository billRepository;
	@Autowired
	private ProductRepository productRepository;
	@Autowired
	private ProductCatalogRepository productCatalogRepository;

	@Autowired
	private CategoryRepository categoryRepository;
	@Autowired
	private RejectProductsRepository rejectProductsRepository;

	public static void main(String[] args) {
		SpringApplication.run(GadgetPlusApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		//this.orderRepository.findAll().forEach(System.out::println);
		//this.orderRepository.findAll().forEach(order -> System.out.println(order.toString()));
		//this.billRepository.findAll().forEach(bill -> System.out.println(bill.toString()));
		/*
		var bill = BillEntity.builder()
				.id("b-18")
				.rfc("A34524553")
				.totalAmount(BigDecimal.TEN)
				.build();

		var order = OrderEntity.builder()
				.createdAt(LocalDateTime.now())
				.clientName("Juan")
				.bill(bill)
				.build();

		this.orderRepository.save(order);

		//var orderToDelete = this.orderRepository.findById(18L);
		// this.orderRepository.delete(orderToDelete.get());

		var order = this.orderRepository.findById(1L).orElseThrow();
		var product1 = ProductEntity.builder().quantity(BigInteger.ONE).build();
		var product2 = ProductEntity.builder().quantity(BigInteger.TWO).build();

		var products = List.of(product1, product2);
		order.setProduct(products);
		products.forEach(product -> product.setOrder(order));
		this.orderRepository.save(order);
		*/
		/*
		var productCatalog1 = this.productCatalogRepository.findAll().get(0);
		var productCatalog2 = this.productCatalogRepository.findAll().get(4);
		var productCatalog3 = this.productCatalogRepository.findAll().get(7);

		var order =this.orderRepository.findById(1L).get();

		var product1 = ProductEntity.builder().quantity(BigInteger.ONE).build();
		var product2 = ProductEntity.builder().quantity(BigInteger.TWO).build();
		var product3 = ProductEntity.builder().quantity(BigInteger.TEN).build();

		var products = List.of(product1, product2, product3);

		product1.setCatalog(productCatalog1);
		product2.setCatalog(productCatalog2);
		product3.setCatalog(productCatalog3);

		order.setProduct(products);
		products.forEach(p -> p.setOrder(order));
		this.orderRepository.save(order);
*/
/*
		final var HOME = this.categoryRepository.findById(1L).orElseThrow();
		final var OFFICE = this.categoryRepository.findById(2L).orElseThrow();

		this.productCatalogRepository.findAll().forEach(product -> {
			if(product.getDescription().contains("home")){
				product.addCategory(HOME);
			}
			if(product.getDescription().contains("office")){
				product.addCategory(OFFICE);
			}
			this.productCatalogRepository.save(product);
		});


		var random = new Random();
		var productsCatalog = new LinkedList<>(this.productCatalogRepository.findAll());
		IntStream.range(0, productsCatalog.size()).forEach(i -> {
			var idOrderRandom = random.nextLong(16)+1;
			var orderRandom = this.orderRepository.findById(idOrderRandom).orElseThrow();
			var product = ProductEntity.builder()
					.quantity(BigInteger.valueOf(random.nextInt(5)+1))
					.catalog(productsCatalog.poll())
					.build();
			orderRandom.addProduct(product);
			product.setOrder(orderRandom);
			this.orderRepository.save(orderRandom);
		});*/

		//this.rejectProductsRepository.findAll().forEach(System.out::println);
    }
}
