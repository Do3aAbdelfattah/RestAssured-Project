package SSO_Endpoints;

import DataDrivenPackage.ReadData;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.commons.lang3.ObjectUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static LIMRA_Endpoints.RequestsSetup.*;

import java.io.IOException;

public class LoginTestCases
{
    Response response;

    @BeforeClass
    public void setup()
    {
        // Base URI for {{SSO_URL}}
        RestAssured.baseURI = "https://limrauatapp.acig.com.sa/sso/api";
    }

    /*Verify that user can be successfully authenticated with valid iqamaNo and password.
    * Verify that the status code is 200*/
    //@Test(dataProvider = "read_data")
    @Test(groups = {"SSO_Login"}, priority = 1)
    public void VerifyThatUserCanBeSuccessfullyAuthenticatedWith_ValidIqamaNoAndPassword()
    {
        //Perform login request using the passed iqamaNo and password
        response = SSOLogin_Request("1096864408", "LbPpMDFOx8ftaVDpKTgBPw==");

        // assert that the login is done successfully
        Assert.assertEquals(response.jsonPath().getString("st.statusCode"), "S");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 200);
    }
    //Verify that the response contains authentication token when user is authenticated successfully.
    @Test(groups = {"SSO_Login"}, priority = 2)
    public void VerifyThatResponseContains_AuthenticationToken_WhenUserIsAuthenticatedSuccessfully()
    {
        //get response as json format and get the token
        String extracted_token = response.jsonPath().getString("token");
        Assert.assertNotEquals(extracted_token,null);

        //get the refresh token
        String refreshToken = response.jsonPath().getString("ssoRefreshToken");
        Assert.assertNotEquals(refreshToken,null);
    }

    /*Verify that authentication fails when login with wrong iqamaNo.
     * Verify that status code is 400*/
    @Test(groups = {"SSO_Login"}, priority = 3)
    public void VerifyThatAuthenticationFails_WhenLoginWithWrongIqamaNo()
    {
        //Perform login request using the passed iqamaNo and password
        response = SSOLogin_Request("9492137712", "Rn0tKZ8CJy3fb3cmyMxnMw==");

        // assert that the login is failed
        Assert.assertEquals(response.jsonPath().getString("st.statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);
    }
    //Verify that the response contains error message indicates invalid Id/password when try to login with wrong iqamaNo
    @Test(groups = {"SSO_Login"}, priority = 4)
    public void VerifyTheErrorMessage_WhenLoginWithWrongIqamaNo()
    {
        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("st.statusDesc"), "Invalid ID Number/password");
    }
    //Verify that response doesn't contain authentication token when try to login with wrong iqamaNo.
    @Test(groups = {"SSO_Login"}, priority = 5)
    public void VerifyThatResponseDoesnotContainToken_WhenLoginWithWrongIqamaNo()
    {
        //get response as json format and get the token
        String extracted_token = response.jsonPath().getString("token");
        //Assert that the token is null
        Assert.assertEquals(extracted_token, null);
    }

    /*Verify that authentication fails when login with wrong password
    * Verify that status code is 400*/
    @Test(groups = {"SSO_Login"}, priority = 6)
    public void VerifyThatAuthenticationFails_WhenLoginWithWrongPassword()
    {
        //Perform login request using the passed iqamaNo and password
        response = SSOLogin_Request("2492137712", "rNBvEM4RWrOyNjU2nKgwgw==");

        // assert that the login is failed
        Assert.assertEquals(response.jsonPath().getString("st.statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);
    }
    //Verify that the response contains error message indicates invalid Id/password
    @Test(groups = {"SSO_Login"}, priority = 7)
    public void VerifyTheErrorMessage_WhenLoginWithWrongPassword()
    {
        //Assert the displayed error message when login with wrong password
        Assert.assertEquals(response.jsonPath().getString("st.statusDesc"), "Dear User,Invalid Id /  Password you Have 4 More Attempts");
    }
    //Verify that response doesn't contain authentication token when try to login with wrong password
    @Test(groups = {"SSO_Login"}, priority = 8)
    public void VerifyThatResponseDoesnotContainToken_WhenUserLoginWithWrongPassword()
    {
        //get response as json format and get the token
        String extracted_token = response.jsonPath().getString("token");
        //Assert that the token is null
        Assert.assertEquals(extracted_token, null);
    }

    /*Verify displaying error message indicating that "account has been blocked"when trying to login after 5 wrong attempts.
     * Assert that status code is 400
     * Assert the message of blocking after 5 wrong attempts*/
    @Test(groups = {"SSO_Login"}, priority = 9)
    public void VerifyErrorMessage_WhenTryToLoginForTheFifthWrongAttempt()
    {
        int wrongAttempts = 0;
        while (wrongAttempts < 5)
        {
            //Perform login request using the passed iqamaNo and password
            response = SSOLogin_Request("2557040298", "L5DtyhBvpBVdCTWesDOCNg==");

            // assert that the login is failed
            Assert.assertEquals(response.jsonPath().getString("st.statusCode"), "F");

            // Assert response status code
            Assert.assertEquals(response.getStatusCode(), 400);

            wrongAttempts++;

            if(wrongAttempts==5)
            {
                //Assert the error message when login with wrong password for the fifth time
                Assert.assertEquals(response.jsonPath().getString("st.statusDesc"),"Dear User, Your Account is Blocked Due To Invalid Login Attemts, We Sent You Link To Your Register Email Please Update Your Password Or Contact Custome Care");
                break;
            }
            //Assert the displayed error message for every time login with wrong password
            //Assert.assertEquals(response.jsonPath().getString("st.statusDesc"), "Dear User,Invalid Id /  Password you Have "+(5-wrongAttempts)+" More Attempts");
        }
    }

    /*Verify That User Can't login with in-active account
    Verify that the response contains error message indicates in-active account.
     * Assert that status code is 400*/
    @Test(groups = {"SSO_Login"}, priority = 10)
    public void VerifyTheErrorMessage_WhenLoginWithInactiveAccount()
    {
        //Perform login request using the passed iqamaNo and password
        response = SSOLogin_Request("2557040298", "1/l7E4vrSVCVt1xonYaNmA==");

        // assert that the login is failed
        Assert.assertEquals(response.jsonPath().getString("st.statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("st.statusDesc"), "Dear User,Your Registration Blocked Due To Invalid Password Attemts,We Sent You Link To Your Register Email Please Update Your Password Or Contact Custome Care");
    }
    //Verify that response doesn't contain authentication token when try to login with Inactive Account
    @Test(groups = {"SSO_Login"}, priority = 11)
    public void VerifyThatResponseDoesnotContainToken_WhenLoginWithInactiveAccount()
    {
        //get response as json format and get the token
        String extracted_token = response.jsonPath().getString("token");
        //Assert that the token is null
        Assert.assertEquals(extracted_token, null);
    }

    /*Verify that the authentication fails when login with empty iqamaNo
     * Assert that status code is 400*/
    @Test(groups = {"SSO_Login"}, priority = 12)
    public void VerifyThatTheAuthenticationFails_WhenLoginWithEmptyIqamaNo()
    {
        //Perform login request using the passed iqamaNo and password
        response = SSOLogin_Request("", "m8kJ8DSxkx52zHbwz5gITg==");

        // assert that the login is failed
        Assert.assertEquals(response.jsonPath().getString("st.statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);
    }
    //Verify that the response displays error message indicating that the iqamaNo can't be empty
    @Test(groups = {"SSO_Login"}, priority = 13)
    public void VerifyTheErrorMessage_WhenLoginWithEmptyIqamaNo()
    {
        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("st.statusDesc"), "Required ID Number/password");
    }

    /*Verify that the authentication fails when login with empty password.
     * Assert that status code is 400*/
    @Test(groups = {"SSO_Login"}, priority = 14)
    public void VerifyThatAuthenticationFails_WhenLoginWithEmptyPassword()
    {
        //Perform login request using the passed iqamaNo and password
        response = SSOLogin_Request("1096864408", "");
        // assert that the login is failed
        Assert.assertEquals(response.jsonPath().getString("st.statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);
    }
    //Verify that the response displays error message indicating that the password can't be empty
    @Test(groups = {"SSO_Login"}, priority = 15)
    public void VerifyTheErrorMessage_WhenLoginWithEmptyPassword()
    {
        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("st.statusDesc"), "Required ID Number/password");
    }

    @DataProvider
    public Object[][] read_data() throws IOException
    {
        return ReadData.readExcelData("C:\\Users\\user\\Documents\\Data Driven.xlsx","Login");
    }

}
