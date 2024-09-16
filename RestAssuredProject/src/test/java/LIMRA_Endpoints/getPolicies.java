package LIMRA_Endpoints;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static LIMRA_Endpoints.RequestsSetup.*;

public class getPolicies
{
    String requestBody, endpoint, DecryptedResponse;
    Response response;

    /*Before running test cases,
    Login to generate user's token and get reg number
    which are used for getting user's policies.*/
    @BeforeClass
    public void Setup() throws Exception
    {
        /*Choose to login with old LIMRA login or New SSO login (Auth) before getting policies*/
        //Old_LIMRA_login();
        New_SSO_login();

        /*Configuration Setup*/
        // Base URI for {{LIMRA_URL}}
        RestAssured.baseURI = "https://limrauatapp.acig.com.sa/TestDrOnlineApi/Api";
    }
    //Verify that user can get Motor policies successfully using the current generated token after login
    @Test(groups = {"SSO_Login"}, priority = 1)
    public void Check_getMotorPolicies_AfterLoginSuccessfully() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //prepare the endpoint
        endpoint = "/PolicySettings/getPolicies";

        //Perform "getPolicies" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        String EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("the Motor policies: "+ DecryptedResponse);

        // Assert that the response body contains "PolicyNo"
        Assert.assertTrue(DecryptedResponse.contains("PolicyNo"),"the response doesn't have policy number");
    }

    //Verify that user can get MedMal policies successfully using the current generated token after login
    @Test(groups = {"SSO_Login"}, priority = 2)
    public void  Check_getMedMalPolicies_AfterLoginSuccessfully() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getMedmalPolicies";

        // Perform "getMedMalPolicies" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        String EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("the MedMal policies: "+ DecryptedResponse);
    }

    //Verify that user can get Travel policies successfully using the current generated token after login
    @Test(groups = {"SSO_Login"}, priority = 3)
    public void Check_getTravelPolicies_AfterLoginSuccessfully() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getTravelPolicies";

        // Perform "getTravelPolicies" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        String EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("the Travel policies: "+ DecryptedResponse);
    }

    //Verify that user can get policy dashboard info successfully using the current generated token after login
    @Test(groups = {"SSO_Login"}, priority = 4)
    public void Check_getPolicyDashboardInfo_AfterLoginSuccessfully() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getPolicyDashboardInfo";

        // Perform "getPolicyDashboardInfo" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        String EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("Policy Dashboard info: "+ DecryptedResponse);
    }

    //Verify that user can get DH policies successfully using the current generated token after login
    @Test(groups = {"SSO_Login"}, priority = 5)
    public void Check_getDHPolicies_AfterLoginSuccessfully() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_DHList_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/GetPoliciesList_DH";

        // Perform "GetPoliciesList_DH" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        String EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("DH Policies: "+ DecryptedResponse);
    }
}
