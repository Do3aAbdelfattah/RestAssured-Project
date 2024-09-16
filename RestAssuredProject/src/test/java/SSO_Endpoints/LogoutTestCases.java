package SSO_Endpoints;

import AESPackage.AES_EncDec;
import LIMRA_Endpoints.RequestsSetup;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static LIMRA_Endpoints.RequestsSetup.*;
import LIMRA_Endpoints.getPolicies.*;


public class LogoutTestCases
{
    Response response;
    String requestBody,endpoint;

    @BeforeClass
    public void setup()
    {
        /*In order to verify that logout is performed successfully,
        * First login with a valid user
        * Then, Logout with the same user
        * After that, run test cases to verify that user can't get policies or proposals after logout */
        New_SSO_login(); //Login
    }

    @Test(groups = {"SSO_Logout"}, priority = 1)
    public void VerifyThatUserCan_LogoutSuccessfully()
    {
        //Perform the logout get request using token as query parameter
        response = RestAssured.given().queryParam("token", getToken())
                                       .get("/Account/LogoutLimra");
        // Print the response for debugging
        response.prettyPrint();

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 200);

        RestAssured.baseURI = "https://limrauatapp.acig.com.sa/TestDrOnlineApi/Api";// set up the base URL for LIMRA Endpoints
    }

    //Verify that user can't get Motor policies after logout, Assert that the status code is 401 "Unauthorized Access.."
    @Test(groups = {"SSO_Logout"}, priority = 2)
    public void VerifyThatUserCannotGet_MotorPolicies_AfterLogout() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //prepare the endpoint
        endpoint = "/PolicySettings/getPolicies";

        //Perform "getPolicies" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that response status code is 401
        Assert.assertEquals(response.getStatusCode(), 401);
        //Assert that response message is "unauthorized access"
        Assert.assertEquals(response.jsonPath().getString("Message"), "Unauthorized Access..");
    }
    //Verify that user can't get MedMal policies after logout, Assert that the status code is 401 "Unauthorized Access.."
    @Test(groups = {"SSO_Logout"}, priority = 3)
    public void VerifyThatUserCannotGet_MedMalPolicies_AfterLogout() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //prepare the endpoint
        endpoint = "/PolicySettings/getMedmalPolicies";

        //Perform "getMedmalPolicies" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that response status code is 401
        Assert.assertEquals(response.getStatusCode(), 401);
        //Assert that response message is "unauthorized access"
        Assert.assertEquals(response.jsonPath().getString("Message"), "Unauthorized Access..");
    }

    //Verify that user can't get Travel policies after logout, Assert that the status code is 401 "Unauthorized Access.."
    @Test(groups = {"SSO_Logout"}, priority = 4)
    public void VerifyThatUserCannotGet_TravelPolicies_AfterLogout() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //prepare the endpoint
        endpoint = "/PolicySettings/getTravelPolicies";

        //Perform "getTravelPolicies" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that response status code is 401
        Assert.assertEquals(response.getStatusCode(), 401);
        //Assert that response message is "unauthorized access"
        Assert.assertEquals(response.jsonPath().getString("Message"), "Unauthorized Access..");
    }

    //Verify that user can't get PolicyDashboardInfo after logout, Assert that the status code is 401 "Unauthorized Access.."
    @Test(groups = {"SSO_Logout"}, priority = 5)
    public void VerifyThatUserCannotGet_PolicyDashboardInfo_AfterLogout() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //prepare the endpoint
        endpoint = "/PolicySettings/getPolicyDashboardInfo";

        //Perform "getPolicyDashboardInfo" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that response status code is 401
        Assert.assertEquals(response.getStatusCode(), 401);
        //Assert that response message is "unauthorized access"
        Assert.assertEquals(response.jsonPath().getString("Message"), "Unauthorized Access..");
    }
    //Verify that user can't get PoliciesList_DH after logout, Assert that the status code is 401 "Unauthorized Access.."
    @Test(groups = {"SSO_Logout"}, priority = 6)
    public void VerifyThatUserCannotGet_PoliciesList_DH_AfterLogout() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_DHList_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/GetPoliciesList_DH";

        // Perform "GetPoliciesList_DH" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that response status code is 401
        Assert.assertEquals(response.getStatusCode(), 401);
        //Assert that response message is "unauthorized access"
        Assert.assertEquals(response.jsonPath().getString("Message"), "Unauthorized Access..");
    }
    //Verify that user can't get Motor Proposals after logout, Assert that the status code is 401 "Unauthorized Access.."
    @Test(groups = {"SSO_Logout"}, priority = 7)
    public void VerifyThatUserCannotGet_MotorProposals_AfterLogout() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_ProposalList_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getProposalList";

        // Perform "getProposalList" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that response status code is 401
        Assert.assertEquals(response.getStatusCode(), 401);
        //Assert that response message is "unauthorized access"
        Assert.assertEquals(response.jsonPath().getString("Message"), "Unauthorized Access..");
    }
    //Verify that user can't get Travel Proposals after logout, Assert that the status code is 401 "Unauthorized Access.."
    @Test(groups = {"SSO_Logout"}, priority = 8)
    public void VerifyThatUserCannotGet_TravelProposals_AfterLogout() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getTravelProposals";

        // Perform "getTravelProposals" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that response status code is 401
        Assert.assertEquals(response.getStatusCode(), 401);
        //Assert that response message is "unauthorized access"
        Assert.assertEquals(response.jsonPath().getString("Message"), "Unauthorized Access..");
    }
    //Verify that user can't get MedMal Proposals after logout, Assert that the status code is 401 "Unauthorized Access.."
    @Test(groups = {"SSO_Logout"}, priority = 9)
    public void VerifyThatUserCannotGet_MedMalProposals_AfterLogout() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getMedmalProposals";

        // Perform "getMedmalProposals" request
        response = perform_Post_Request(endpoint, requestBody);

        //response.prettyPrint();
        // Assert that response status code is 401
        Assert.assertEquals(response.getStatusCode(), 401);
        //Assert that response message is "unauthorized access"
        Assert.assertEquals(response.jsonPath().getString("Message"), "Unauthorized Access..");
    }
    //Verify that user can't get MedMal Proposals after logout, Assert that the status code is 401 "Unauthorized Access.."
    @Test(groups = {"SSO_Logout"}, priority = 10)
    public void VerifyThatUserCannotGet_DHProposals_AfterLogout() throws Exception
    {
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_DHList_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/GetProposalList_DH";

        // Perform "GetProposalList_DH" request
        response = perform_Post_Request(endpoint, requestBody);

        //response.prettyPrint();
        // Assert that response status code is 401
        Assert.assertEquals(response.getStatusCode(), 401);
        //Assert that response message is "unauthorized access"
        Assert.assertEquals(response.jsonPath().getString("Message"), "Unauthorized Access..");
    }




}
