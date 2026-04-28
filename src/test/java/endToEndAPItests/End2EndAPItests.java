package endToEndAPItests;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.*;
import static io.restassured.matcher.RestAssuredMatchers.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class End2EndAPItests {
	
	@Test(priority=1)
	void startTest()
	{
		RestAssured.baseURI = "https://rahulshettyacademy.com/";
		Properties prop = new Properties();
		LoginData loginData = new LoginData();
		
		
		try {
			InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties");
			prop.load(is);
			loginData.setUserEmail(prop.getProperty("userName"));
			loginData.setUserPassword(prop.getProperty("password"));
			String response = given()
			.header("Content-Type","application/json")
			.body(loginData)
			.when()
				.post("api/ecom/auth/login")
			.then().log().body().extract().response().asString();
			
			JsonPath js = new JsonPath(response);
			String token = js.getString("token");
			String userId = js.getString("userId");
			System.out.println("our token is : "+token );
			String loginMessage = js.getString("message");
			System.out.println(loginMessage);
			
			//Creating Product
			String productResponse = given()
				//.header("Content-Type","multipart/form-data")
				.header("Authorization",token)
				.header("Accept","*/*")
				.param("productName", "TestProduct - JAVA")
				.param("productAddedBy",userId)
				.param("productCategory", "Technology")
				.param("productSubCategory","BackEnd")
				.param("productPrice", "8908")
				.param("productDescription", "JAVA LOGO")
				.param("productFor", "All")
				.multiPart("productImage",new File("C:/Users/arjun/Postman/files/icons8-java-logo-48.jpeg"))
			.when()
				.post("api/ecom/product/add-product")
			.then()
				.log().body().assertThat().statusCode(201).extract().response().asString();
			JsonPath productjs =  Converter.responseToJson(productResponse);
			String productId = productjs.getString("productId");
			String productAddedMessage = productjs.getString("message");
			System.out.println(productAddedMessage);
			Assert.assertEquals(productAddedMessage, "Product Added Successfully");
			
			
			//Creating Order
			OrderDetails od = new OrderDetails();
			od.setCountry(prop.getProperty("location"));
			od.setProductOrderedId(productId);
			Order orders = new Order();
			List<OrderDetails> ods = new ArrayList<OrderDetails>();
			ods.add(od);
			orders.setOrders(ods);
			
			String orderResponse = given()
				.header("Authorization",token)
				.header("Content-Type","application/json")
				.body(orders)
			.when()
				.post("/api/ecom/order/create-order")
			.then()
				.log().body().assertThat().statusCode(201).contentType("application/json")
				.extract().response().asString();
			JsonPath orderJs = Converter.responseToJson(orderResponse);
			Assert.assertEquals(orderJs.getString("message"), "Order Placed Successfully");
			String orderId = orderJs.getString("orders[0]");
			
			
			//view the created Order
			String viewOrder =given()
			.header("Authorization",token)
			.queryParam("id", orderId)
		.when()
			.get("api/ecom/order/get-orders-details")
		.then()
			.assertThat().statusCode(200).extract().response().asString();
			
			JsonPath viewOrderJs = Converter.responseToJson(viewOrder);	
			String orderFetchMessage = viewOrderJs.getString("message");
			System.out.println(orderFetchMessage);
			Assert.assertEquals(productId, viewOrderJs.getString("data.productOrderedId"));
			Assert.assertEquals(userId, viewOrderJs.getString("data.orderById"));
			Assert.assertEquals(prop.getProperty("userName"), viewOrderJs.getString("data.orderBy"));
			
			
			//Deleting the product
			
			String deleteResp = given()
			.header("Authorization",token)
			.pathParam("productId",productId)
		.when()
			.delete("/api/ecom/product/delete-product/{productId}")
		.then()
			.assertThat().statusCode(200).extract().response().asString();
			
			JsonPath deleteJS = Converter.responseToJson(deleteResp);
			String deleteMessage = deleteJS.getString("message");
			System.out.println(deleteMessage);
			Assert.assertEquals(deleteMessage,"Product Deleted Successfully");
				
			
			
			
		} catch (Exception e) {
			// TODO: handle exception
		}
		
	}

}
