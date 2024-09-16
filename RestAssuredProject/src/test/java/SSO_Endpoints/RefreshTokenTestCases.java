package SSO_Endpoints;

import LIMRA_Endpoints.RequestsSetup;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

//import static LIMRA_Endpoints.RequestsSetup.New_SSO_login;
import static LIMRA_Endpoints.RequestsSetup.*;

public class RefreshTokenTestCases
{
    String NewRefreshToken, NewToken, current_RefreshToken, requestBody, endpoint,EncryptedResponse,DecryptedResponse;
    Response response;

    //perform refresh token then setup the new token to be used in getting the policies and proposals
    public void SetUp_BeforeGettingPoliciesAndProposals_AfterRefreshToken()
    {
        //Perform the refreshToken Request
        response = RefreshTokenRequest(current_RefreshToken);

        //get the newly generated token
        NewToken = response.jsonPath().getString("token");

        //set the newly generated token as the used token to get proposals and policies
        setToken(NewToken);

        // set up the base URL for LIMRA Endpoints
        RestAssured.baseURI = "https://limrauatapp.acig.com.sa/TestDrOnlineApi/Api";
    }

    //Login first before each test case
    @BeforeMethod
    public void login()
    {
        New_SSO_login();
        //get the generated refresh token from login
        current_RefreshToken = getRefreshToken();
    }

    //Verify that login response contains refresh token
    @Test(groups = {"SSO_RefreshToken"}, priority = 1)
    public void VerifyThatLoginResponseBody_ContainsRefreshToken()
    {
        //assert that the retrieved refresh token from login not equal null
        Assert.assertNotEquals(current_RefreshToken,null);
    }

    /*Verify that RefreshToken response contains new token and new refresh token
    assert that status code is 200
    Extract the new token and new refresh token
    * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 2)
    public void VerifyThatRefreshTokenResponse_ContainsNewTokenAndNewRefreshToken()
    {
        //Perform the refreshToken Request
        response = RefreshTokenRequest(current_RefreshToken);
        // assert that refreshToken is done successfully
        Assert.assertEquals(response.jsonPath().getString("st.statusCode"), "S");

        //assert that status code is 200
        Assert.assertEquals(response.getStatusCode(),200);

        //get the newly generated token
        NewToken = response.jsonPath().getString("token");
        //assert that the newly generated token not equal null
        Assert.assertNotEquals(NewToken, null);

        //set the current refresh token as the newly generated refresh token
        NewRefreshToken = response.jsonPath().getString("ssoRefreshToken");
        //assert that the newly generated refresh token not equal null
        Assert.assertNotEquals(NewRefreshToken, null);
    }

    //Verify that newly generated refresh token can be used to generate new token
    @Test(groups = {"SSO_RefreshToken"}, priority = 3)
    public void VerifyThatNewlyGeneratedRefreshToken_CanBeUsedToGenerateNewToken()
    {
        /*Perform refreshToken request twice;
        In the first time: Use the generated refresh token from login endpoint
        In the second time: Use the newly generated refresh token from RefreshToken endpoint*/
        for(int i=0; i<2; i++)
        {
            //Perform the refreshToken Request
            response = RefreshTokenRequest(current_RefreshToken);

            // assert that refreshToken is done successfully
            Assert.assertEquals(response.jsonPath().getString("st.statusCode"), "S");

            //assert that status code is 200
            Assert.assertEquals(response.getStatusCode(), 200);

            //get the newly generated token
            NewToken = response.jsonPath().getString("token");
            //assert that the newly generated token not equal null
            Assert.assertNotEquals(NewToken, null);

            //set the current refresh token as the newly generated refresh token
            current_RefreshToken = response.jsonPath().getString("ssoRefreshToken");
        }
    }

    /*Verify that refresh token can't be used more than once
    Assert that status code is 400
    Assert the displayed error message
    * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 4)
    public void VerifyDisplayedErrorMessage_WhenUsingSameRefreshToken_MoreThanOnce()
    {
        int NumberOfUsage_RefreshToken = 0;
        while (true)
        {
            //Perform the refreshToken Request
            response = RefreshTokenRequest(current_RefreshToken);

            NumberOfUsage_RefreshToken++;
            if (NumberOfUsage_RefreshToken ==2)
            {
                //assert that status code is 400
                Assert.assertEquals(response.getStatusCode(), 400);

                //assert the displayed error message
                Assert.assertEquals(response.jsonPath().getString("errors"),"[Expired Refresh Token]");
                break;
            }
        }
    }

    /*Verify that refresh token can't be used with invalid format
    Assert that status code is 400
    Assert the displayed error message
    * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 5)
    public void VerifyDisplayedErrorMessage_WhenUsingRefreshToken_WithInvalidFormat()
    {
        //Perform the refreshToken Request using refresh token with invalid format
        response = RefreshTokenRequest("976F7461C0F691F9877C25E8728B2E2C354F6E7B5C9D1819B1C5C114D79DB348");

        //assert that status code is 400
        Assert.assertEquals(response.getStatusCode(), 400);

        //assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("errors"),"[Invalid Refresh Token]");
    }

    /*Verify that refresh token can't be used after logout
    Assert that status code is 400
    Assert the displayed error message
    * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 6)
    public void VerifyDisplayedErrorMessage_WhenUsingRefreshToken_AfterLogout()
    {
        //First, logout with the user's token generated from login response body
        Response LogoutResponse = RestAssured.given()
                                        .queryParam("token", getToken())
                                        .get("/Account/LogoutLimra");
        //Then, Perform the refreshToken Request
        response = RefreshTokenRequest(current_RefreshToken);

        //assert that status code is 400
        Assert.assertEquals(response.getStatusCode(), 400);

        //assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("errors"),"[Expired Refresh Token]");
    }

    /*
    Verify that new generated token can be used to get motor policies
    * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 7)
    public void Check_GetMotorPolicies_UsingNewlyGeneratedToken_AfterRefreshToken() throws Exception
    {
        //perform refresh token then setup the new token to be used in getting the policies and proposals
        SetUp_BeforeGettingPoliciesAndProposals_AfterRefreshToken();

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
    /*
    Verify that new generated token can be used to get MedMal policies
    * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 8)
    public void Check_GetMedMalPolicies_UsingNewlyGeneratedToken_AfterRefreshToken() throws Exception
    {
        //perform refresh token then setup the new token to be used in getting the policies and proposals
        SetUp_BeforeGettingPoliciesAndProposals_AfterRefreshToken();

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
    /*
   Verify that new generated token can be used to get Travel policies
   * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 9)
    public void Check_GetTravelPolicies_UsingNewlyGeneratedToken_AfterRefreshToken() throws Exception
    {
        //perform refresh token then setup the new token to be used in getting the policies and proposals
        SetUp_BeforeGettingPoliciesAndProposals_AfterRefreshToken();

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
    /*
   Verify that new generated token can be used to get Dashboard Info policies
   * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 10)
    public void Check_getPolicyDashboardInfo_UsingNewlyGeneratedToken_AfterRefreshToken() throws Exception
    {
        //perform refresh token then setup the new token to be used in getting the policies and proposals
        SetUp_BeforeGettingPoliciesAndProposals_AfterRefreshToken();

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
    /*
    Verify that new generated token can be used to get motor proposals
    * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 11)
    public void Check_GetMotorProposals_UsingNewlyGeneratedToken_AfterRefreshToken() throws Exception
    {
        //perform refresh token then setup the new token to be used in getting the policies and proposals
        SetUp_BeforeGettingPoliciesAndProposals_AfterRefreshToken();

        /*get Motor proposal list*/
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_ProposalList_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getProposalList";

        // Perform "getProposalList" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("Motor Proposal list: "+ DecryptedResponse);
    }
    /*
   Verify that new generated token can be used to get travel proposals
   * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 12)
    public void Check_getTravelProposals_UsingNewlyGeneratedToken_AfterRefreshToken() throws Exception
    {
        //perform refresh token then setup the new token to be used in getting the policies and proposals
        SetUp_BeforeGettingPoliciesAndProposals_AfterRefreshToken();

        /*get Travel proposal list*/
        // Prepare the request body
        requestBody = "{\"Payload\":\""+Encrypt_Policies_Proposals_RequestBody()+"\"}";
        //Prepare the endpoint
        endpoint = "/PolicySettings/getTravelProposals";

        // Perform "getTravelProposals" request
        response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        DecryptedResponse = Decrypt_ResponseBody(EncryptedResponse);

        //Print the plain response
        System.out.println("Travel Proposals: "+ DecryptedResponse);
    }
    /*
    Verify that new generated token can be used to get MedMal proposals
    * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 13)
    public void Check_getMedMalProposals_UsingNewlyGeneratedToken_AfterRefreshToken() throws Exception
    {
        //perform refresh token then setup the new token to be used in getting the policies and proposals
        SetUp_BeforeGettingPoliciesAndProposals_AfterRefreshToken();

        /*get MedMal proposal list*/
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
    /*
    Verify that new generated token can be used to get DH proposals
    * */
    @Test(groups = {"SSO_RefreshToken"}, priority = 14)
    public void Check_getDHProposals_UsingNewlyGeneratedToken_AfterRefreshToken() throws Exception
    {
        //perform refresh token then setup the new token to be used in getting the policies and proposals
        SetUp_BeforeGettingPoliciesAndProposals_AfterRefreshToken();

        /*get DH proposal list*/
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
