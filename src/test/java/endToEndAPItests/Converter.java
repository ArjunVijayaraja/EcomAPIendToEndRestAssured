package endToEndAPItests;

import io.restassured.path.json.JsonPath;

public class Converter {
	
	public static JsonPath responseToJson(String response)
	{
		JsonPath js = new JsonPath(response);
		return js;
	}

}
