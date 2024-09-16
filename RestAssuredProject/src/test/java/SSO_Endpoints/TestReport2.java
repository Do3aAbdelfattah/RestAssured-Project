package SSO_Endpoints;
import DataDrivenPackage.ReadData;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;

public class TestReport2
{
    @Test(groups = {"testgroup2"})
    public void test_report()
    {
        RestAssured.baseURI ="https://66ab5c19636a4840d7ca539f.mockapi.io/v1";
        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .get("/users");
        response.prettyPrint();
        Assert.assertEquals(response.jsonPath().getString("[0].name"), "Cody Stoltenberg");
    }


}
