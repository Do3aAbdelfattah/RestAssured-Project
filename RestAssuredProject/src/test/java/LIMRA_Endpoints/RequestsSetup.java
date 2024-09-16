package LIMRA_Endpoints;

import AESPackage.AES_EncDec;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;

public class RequestsSetup
{
    static String Token, RegNumber, refreshToken;
    // secret key string (must be at least 16 bytes long)
    static String keyString = "7600@Ac!g_0n1!n$";;
    // IV as Base64 string (should be 16 bytes long for AES)
    static String ivString = "7600@Ac!g_0n1!n$";

    //get the token for current user
    public static String getToken()
    {
        return Token;
    }
    //set the token as the generated token from RefreshToken endpoint
    public static void setToken(String generatedTokenFromRefreshToken)
    {
        Token = generatedTokenFromRefreshToken;
    }
    //get the refresh token for current user
    public static String getRefreshToken()
    {
        return refreshToken;
    }

    /*Before running test cases,
    Login to generate user's token and get reg number
    which are used for getting user's policies and proposals.*/
    public static void Old_LIMRA_login() throws Exception
    {
        /*Configuration Setup*/
        // Base URI for {{LIMRA_URL}}
        RestAssured.baseURI = "https://limrauatapp.acig.com.sa/TestOnlinePayfortApi/API";
        // the initiative value of token used for login endpoint
        Token = "SqYOj9yTo5NslP4JyA2pAvQmGDrP1CC2yCGkEvPBPXngK44PU1NLMuffE9DP3oLIqjrcKqFvj/R72ucn5az23tSjO9M1uzaRFZcEhSO+zCSGSqBszUp1R/IfjGsl+l8u87eD4z5+uT9EDGaRb9pQVBIc78y5TURW";

        //Encrypt the login request body
        String encryptrdRequestBody= Encrypt_Login_RequestBody("2322087087","m8kJ8DSxkx52zHbwz5gITg==");

        //concat "payload" to the encrypted request body
        String requestBody = "{\"Payload\":\""+encryptrdRequestBody+"\"}";
        //prepare the endpoint
        String endpoint = "/Registration/Login";

        //Perform "login" request
        Response response = perform_Post_Request(endpoint, requestBody);

        // Assert that status code is 200
        Assert.assertEquals(response.getStatusCode(), 200);

        //get the encrypted response body
        String EncryptedResponse= response.jsonPath().getString("PayloadResponse");

        //Decrypt the response body
        String DecryptedResponse= Decrypt_ResponseBody(EncryptedResponse);

        // Convert the decrypted response string to JsonObject to extract the token and reg number
        JsonObject jsonPlainResponse = JsonParser.parseString(DecryptedResponse).getAsJsonObject();

        //Set the current token as the extracted token from response body
        Token = jsonPlainResponse.get("token").getAsString();
        System.out.println("the extracted token: "+ Token);

        //Set the current reg number as the extracted reg number
        RegNumber = jsonPlainResponse.get("RegNo").getAsString();
        System.out.println("the reg number: "+ RegNumber);
    }

    //the new SSO (Auth) endpoint
    public static void New_SSO_login()
    {
        /*Configuration Setup*/
        // Base URI for {{SSO_URL}}
        RestAssured.baseURI = "https://limrauatapp.acig.com.sa/sso/api";

        //Perform login request using the passed iqamaNo and password
        Response response = SSOLogin_Request("2322087087", "m8kJ8DSxkx52zHbwz5gITg==");

        //response.prettyPrint();
        // Assert response status code
        Assert.assertEquals(response.getStatusCode(), 200);

        // Assert that the login is done successfully
        Assert.assertEquals(response.jsonPath().getString("st.statusCode"), "S");

        //Set the current token as the extracted token
        Token = response.jsonPath().getString("token");
        //System.out.println("the extracted token: "+ Token);

        //Set the current reg number
        RegNumber = response.jsonPath().getString("regNo");
        //System.out.println("the reg number: "+ RegNumber);

        //Set the current refresh token as the extracted refresh token
        refreshToken = response.jsonPath().getString("ssoRefreshToken");
        //System.out.println("the refresh token: "+ refreshToken);
    }

    //SSO Login request and return response
    public static Response SSOLogin_Request(String iqamaNo, String password)
    {
        // Prepare the login request body
        String requestBody = "{\n" +
                "  \"iqamaNo\": \""+iqamaNo+"\",\n" +
                "  \"password\": \""+password+"\",\n" +
                "  \"appVersion\": \"1.7\",\n" +
                "  \"deviceId\": \"102.45.40.192\",\n" +
                "  \"ipAddress\": \"102.45.40.192\"\n" +
                "}";
        // Perform the POST request and return the response
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .post("/Account/Auth");
    }
    //RefreshToken Endpoint request and return the response
    public static Response RefreshTokenRequest(String refreshToken)
    {
        // Prepare the RefreshToken request body
        String requestBody = "{\n" +
                "  \"token\": \""+refreshToken+"\",\n" +
                "  \"appVersion\": \"1.7\",\n" +
                "  \"deviceId\": \"102.45.40.192\",\n" +
                "  \"ipAddress\": \"102.45.40.192\"\n" +
                "}";

        // Perform the RefreshToken POST request
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .post("/Account/RefreshToken");
    }

    //Register Endpoint Request and return response
    public static Response RegisterRequest(String ID,String Email, String Mobile, String DOB)
    {
        // Prepare the register request body
        String requestBody = "{\n" +
                "  \"insuredIdNo\": \""+ID+"\",\n" +
                "  \"emailId\": \""+Email+"\",\n" +
                "  \"mobileNo\": \""+Mobile+"\",\n" +
                "  \"dob\": \""+DOB+"\",\n" +
                "  \"idExpiry\": \"string\",\n" +
                "  \"ipAddress\": \"string\",\n" +
                "  \"isMobile\": true,\n" +
                "  \"lng\": \"AR\",\n" +
                "  \"lang\": \"AR\"\n" +
                "}";
        // Perform the register POST request
        return RestAssured.given().header("Content-Type", "application/json")
                .body(requestBody)
                .post("/Account/Register");
    }

    //Perform the post request using the endpoint and request body, Assert the status code, then return the decrypted response
    public static Response perform_Post_Request(String endpoint, String requestBody) throws Exception
    {
        Response response = RestAssured.given()
                .header("Accept", "application/json, text/plain, */*")
                .header("Accept-Language", "en-US,en;q=0.9")
                .header("Authorization", "Basic ZlZ0dkNXa1hhNmloVGpuZExBb1hIdz09OnBmUDhNcytGdTVNN1Vwc2hHUklXakVuYjJGT3pqRTYwcitLSm1oT3NrcGs9")
                .header("Connection", "keep-alive")
                .header("Content-Type", "application/json")
                .header("Cookie", "_fw_crm_v=46d163d6-b36a-4dd3-f225-59e119270609; _ga=GA1.1.26969945.1721719815; _ga_WWWMYZF2QG=GS1.1.1721719815.1.1.1721721264.26.0.0")
                .header("Origin", "https://limrauatapp.acig.com.sa")
                .header("Referer", "https://limrauatapp.acig.com.sa/TestOnlinePayfort/")
                .header("Sec-Fetch-Dest", "empty")
                .header("Sec-Fetch-Mode", "cors")
                .header("Sec-Fetch-Site", "same-origin")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/127.0.0.0 Safari/537.36")
                .header("apiToken", Token)
                .header("sec-ch-ua", "\"Not)A;Brand\";v=\"99\", \"Google Chrome\";v=\"127\", \"Chromium\";v=\"127\"")
                .header("sec-ch-ua-mobile", "?0")
                .header("sec-ch-ua-platform", "\"Windows\"")
                .body(requestBody)
                .when()
                .post(endpoint);

        return response;
    }
    //Encrypt Request body for (Login)
    public static String Encrypt_Login_RequestBody(String iqamaNo, String password) throws Exception
    {
        // Prepare the login request body
        String plainRequestBody = "{\"IqamaNo\":\""+iqamaNo+"\",\"Password\":\""+password+"\",\"AppVersion\":\"1.7\",\"IpAddress\":\"197.36.206.45\"}";
        // Encrypt the request body
        return AES_EncDec.encrypt(plainRequestBody,keyString,ivString);
    }

    //Encrypt Request body for (getPolicies, getMedmalPolicies, getTravelPolicies, getPolicyDashboardInfo,getTravelProposals, getMedmalProposals)
    public static String Encrypt_Policies_Proposals_RequestBody() throws Exception
    {
        //Request body as a plain text
        String PlainRequestBody = "{\"RegNo\":\""+RegNumber+"\",\"token\":\""+Token+"\"}";

        //Encrypt the plain Request Body and return the Encrypted String
        return AES_EncDec.encrypt(PlainRequestBody,keyString,ivString);//parameters: (Request Body to be encrypted, secret key, IV)
    }

    //Encrypt Request body for (getProposalList)
    public static String Encrypt_ProposalList_RequestBody() throws Exception
    {
        //First Encrypt RegNo using the secret key: ACIGONLINELIVE19
        String encryptedRegNo = AES_EncDec.encrypt(RegNumber,"ACIGONLINELIVE19", "ACIGONLINELIVE19");

        //Then, prepare Request body as a plain text
        String PlainRequestBody = "{\"RegNo\":\""+encryptedRegNo+"\",\"token\":\""+Token+"\"}";

        //Finally, Encrypt the plain Request Body and return the Encrypted String
        return AES_EncDec.encrypt(PlainRequestBody,keyString,ivString);
    }

    //Encrypt Request body for (GetPoliciesList_DH, GetProposalList_DH)
    public static String Encrypt_DHList_RequestBody() throws Exception
    {
        //Encrypt the plain Reg number using key: "7600@Ac!g_0n1!n$" and return the Encrypted String
        return AES_EncDec.encrypt(RegNumber,keyString,ivString);
    }

    public static String Decrypt_ResponseBody(String EncryptedResponseBody) throws Exception
    {
        //Decrypt the Response body and return the Decrypted Text
        return AES_EncDec.decrypt(EncryptedResponseBody,keyString,ivString);//parameters: (encrypted response body, secret key, IV)
    }
}
