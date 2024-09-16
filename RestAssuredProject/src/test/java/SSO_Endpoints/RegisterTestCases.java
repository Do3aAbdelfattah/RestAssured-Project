package SSO_Endpoints;

import DataDrivenPackage.ReadData;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static LIMRA_Endpoints.RequestsSetup.*;

import java.io.IOException;

public class RegisterTestCases
{
    Response response;

    @BeforeClass
    public void setup()
    {
        // Base URI for {{SSO_URL}}
        RestAssured.baseURI = "https://limrauatapp.acig.com.sa/sso/api";
    }

    /*Validate that user can register with valid data successfully
     * Assert that status code is 200
     * Assert that the registration is succeeded
     * Extract the reg number from the response body*/
    @Test(groups = {"SSO_Register"}, priority = 1)
    public void VerifyThatUserCanRegisterWith_ValidDataSuccessfully()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("2073809432", "doaa@iditeg.con", "05383029971", "01-1964");

        //response.prettyPrint();
        // assert that the user is registered successfully
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "S");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 200);
    }
    //Verify that reg number is retrieved in the response body
    @Test(groups = {"SSO_Register"}, priority = 2)
    public void VerifyThatRegNumberRetrievedInResponseBody_WhenUserRegisterSuccessfully()
    {
        //get response as json format and get the reg number
        String regNumber = response.jsonPath().getString("result");
        System.out.println("Reg Number: "+ regNumber);
    }

    /*Validate that user can't register with invalid ID Number not starting with 1 or 2 or 7
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    //@Test(dataProvider = "read_data")
    @Test(groups = {"SSO_Register"}, priority = 3)
    public void VerifyTheDisplayedErrorMessageWhenRegisterWithInvalidIDNumber_NotStartingWith1or2or7()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("9322087087", "sgsd@dhhd.com", "0538302995", "01-1991");

        // Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "ID Does Not Match With NIC Format");
    }
    /*Verify that error message is displayed when try to enter invalid ID number, less than 10 digits in length
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    @Test(groups = {"SSO_Register"}, priority = 4)
    public void VerifyTheDisplayedErrorMessageWhenRegisterWithInvalidIDNumber_LessThan10Digits()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("932208", "sgsd@dhhd.com", "0538302995", "01-1991");

        // Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "ID Does Not Match With NIC Format");
    }
    /*Verify that error message is displayed when try to enter invalid ID number, more than 10 digits in length
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    @Test(groups = {"SSO_Register"}, priority = 5)
    public void VerifyTheDisplayedErrorMessageWhenRegisterWithInvalidIDNumber_MoreThan10Digits()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("9322082222222222", "sgsd@dhhd.com", "0538302995", "01-1991");

        // Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "ID Does Not Match With NIC Format");
    }
    /*Validate that user can't register with Empty ID Number
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    @Test(groups = {"SSO_Register"}, priority = 6)
    public void VerifyTheDisplayedErrorMessageWhenRegisterWith_EmptyIDNumber()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("", "sgsd@dhhd.com", "0538302995", "01-1991");

        // Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "Required ID number");
    }

    /*Validate that user can't register with DOB not correctly related to the ID number
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    @Test(groups = {"SSO_Register"}, priority = 7)
    public void VerifyTheDisplayedErrorMessageWhenRegisterWith_DOBNotCorrectlyRelatedToTheIDNumber()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("2073809432", "sgsd@dhhds.com", "0538302992", "01-1995");

        // Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "The provided inputs does not match NIC records");
    }

    /*Validate that user can't register with Empty DOB
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    @Test(groups = {"SSO_Register"}, priority = 8)
    public void VerifyTheDisplayedErrorMessageWhenRegisterWith_EmptyDOB()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("2225793005", "sgsd@dhhdw.com", "0538302992", "");

        // Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "IqamaNumber Is Required Or Date Of Birth Is Required.");
    }

    /*Validate that user can't register with Empty Mobile Number
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    @Test(groups = {"SSO_Register"}, priority = 9)
    public void VerifyTheDisplayedErrorMessageWhenRegisterWith_EmptyMobileNumber()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("2345237768", "sgsd@dhhcd.com", "", "11-1978");

        //Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "Required Mobile Number");
    }

    /*Validate that Same mobile number can't be used for more than 5 registered users
    pre-requisit: there are already 5 users registered with the same mobile number in the database
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    @Test(groups = {"SSO_Register"}, priority = 10)
    public void VerifyThat_SameMobileNumber_CannotBeUsedForMoreThanFiveRegisteredUsers()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("2345237768", "sgsd@dhhdv.com", "0538302995", "11-1978");

        // Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "Registration Failed! because this Mobile Number Already Existed");
    }

    /*Validate that user can't register with empty Email
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    @Test(groups = {"SSO_Register"}, priority = 11)
    public void VerifyTheDisplayedErrorMessageWhenRegisterWith_EmptyEmail()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("2225793005", "", "0538302991", "05-2006");

        // Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "Required Email");
    }

    /*Verify that Same Email can't be used for more than 5 registered users
    pre-requisit: there are already 5 users registered with the same Email in the database
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    @Test(groups = {"SSO_Register"}, priority = 12)
    public void VerifyThat_SameEmail_CannotBeUsedForMoreThanFiveRegisteredUsers()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("2073809432", "doaa@iditeg.com", "0538302995", "01-1964");

        // Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);

        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "Registration Failed! because this Email Already Existed");
    }

    /*Validate that user is blocked after 5 wrong attempts to register with the same ID number
     * Assert that status code is 400
     * Assert that the registration is failed
     * Assert the displayed error message*/
    //@Test(groups = {"SSO_Register"}, priority = 13)
    public void VerifyThatUser_BlockedAfterFiveWrongAttempts_ToRegisterWithSameIDNumber()
    {
        int WrongAttempts=0;
        while(WrongAttempts<5)
        {
            //Perform Register Endpoint Request and get the response
            response = RegisterRequest("2288344068", "sgsd@dhhd.com", "0538302995", "01-1974");

            // Assert that the registration is failed
            Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");

            // Assert response status code
            Assert.assertEquals(response.getStatusCode(), 400);

            WrongAttempts++;
            if(WrongAttempts==5)
            {
                //Assert the displayed error message after 5 wrong attempts
                Assert.assertEquals(response.jsonPath().getString("statusDesc"), "You Have Reached The Maximum Number Of Registration Attempts Please Try After 24 Hours");
            }
        }
    }

    /*Validate that user can't register with account already exist
    pre-requisit: the user is already registered before
     * Assert that status code is 400
     * Assert that the registration is failed*/
    @Test(groups = {"SSO_Register"}, priority = 14)
    public void VerifyThatUserCannotRegisterWith_AccountAlreadyExist()
    {
        //Perform Register Endpoint Request and get the response
        response = RegisterRequest("2443584913", "agag@ss.com", "0538302993", "01-1996");

        // Assert that the registration is failed
        Assert.assertEquals(response.jsonPath().getString("statusCode"), "F");
    }

    //Verify that the response status code is (400-Bad Request) when register with already exist account
    @Test(groups = {"SSO_Register"}, priority = 15)
    public void VerifyTheStatusCodeWhenRegisterWith_AccountAlreadyExist()
    {
        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 400);
    }

    //Verify that system displays error message indicates that the account already exist
    @Test(groups = {"SSO_Register"}, priority = 16)
    public void VerifyTheDisplayedErrorMessageWhenRegisterWith_AccountAlreadyExist()
    {
        //Assert the displayed error message
        Assert.assertEquals(response.jsonPath().getString("statusDesc"), "Registration Failed! because Registration already existed with this Id Number");
    }

    @DataProvider
    public Object[][] read_data() throws IOException
    {
        return ReadData.readExcelData("C:\\Users\\user\\Documents\\Data Driven.xlsx","Register-InvalidIDNumber");
    }
}
