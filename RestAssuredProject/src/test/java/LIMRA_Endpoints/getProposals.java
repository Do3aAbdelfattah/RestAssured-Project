package LIMRA_Endpoints;

import AESPackage.AES_EncDec;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import static LIMRA_Endpoints.RequestsSetup.*;

public class getProposals
{
    String requestBody, endpoint, DecryptedResponse;
    Response response;

    /*Before running test cases,
    Login to generate user's token and get reg number
    which are used for getting user's proposals.*/
    @BeforeClass
    public void Setup() throws Exception
    {
        /*Choose to login with old LIMRA login or New SSO login (Auth) before getting proposals*/
        //Old_LIMRA_login();
        New_SSO_login();

        /*Configuration Setup*/
        // Base URI for {{LIMRA_URL}}
        RestAssured.baseURI = "https://limrauatapp.acig.com.sa/TestDrOnlineApi/Api/";
    }

    //Verify that user can get motor proposal list successfully using the current generated token after login
    @Test(groups = {"SSO_Login"}, priority = 1)
    public void Check_getMotorProposals_AfterLoginSuccessfully() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_ProposalList_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getProposalList";

        // Perform "getProposalList" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        String EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("Motor Proposal list: "+ DecryptedResponse);
    }

    //Verify that user can get travel proposal list successfully using the current generated token after login
    @Test(groups = {"SSO_Login"}, priority = 2)
    public void Check_getTravelProposals_AfterLoginSuccessfully() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getTravelProposals";

        // Perform "getTravelProposals" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        String EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("Travel Proposals: "+ DecryptedResponse);
    }

    //Verify that user can get MedMal proposals successfully using the current generated token after login
    @Test(groups = {"SSO_Login"}, priority = 3)
    public void Check_getMedMalProposals_AfterLoginSuccessfully() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getMedmalProposals";

        // Perform "getMedmalProposals" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        String EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("MedMal Proposals: "+ DecryptedResponse);
    }

    //Verify that user can get DH proposals successfully using the current generated token after login
    @Test(groups = {"SSO_Login"}, priority = 4)
    public void Check_getDHProposals_AfterLoginSuccessfully() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_DHList_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/GetProposalList_DH";

        // Perform "GetProposalList_DH" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        String EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("DH Proposals: "+ DecryptedResponse);
    }
}
