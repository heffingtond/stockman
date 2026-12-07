package core;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;


import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import beans.UserBean;
import beans.AuthenticationProfileBean;
import beans.EarningsBean;
import beans.FilterDisplayBean;
import beans.FinancialScoresBean;
import beans.MarketOpenBean;
import beans.OrganizationBean;
import beans.ProfileBean;
import beans.QuoteAfterHoursBean;
import beans.QuoteShortBean;
import beans.RatingsSnapshotBean;
import beans.TargetBean;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.AddressException;

public class StockManUtilities
{
	public static String replaceSpecialCharacters( String inString )
	{
		final String SINGLE_QUOTE = "&#39;";
		final String DOUBLE_QUOTE = "&#34;";
		final String LESS_THAN = "&lt;";
		final String GREATER_THAN = "&gt;";
		StringBuffer sb = null;
		if ( inString != null )
		{
			sb = new StringBuffer( inString );
			int totalLength = sb.length();
			for ( int i = totalLength - 1; i >= 0; i-- )
			{
				if ( sb.charAt( i ) == '\'' )
				{
					sb.deleteCharAt( i );
					sb.insert( i, SINGLE_QUOTE );
				}
				else
				if ( sb.charAt( i ) == '"' )
				{
					sb.deleteCharAt( i );
					sb.insert( i, DOUBLE_QUOTE );
				}

			}
			return sb.toString();
		}
		return null;
	}
	
	private static boolean containsNumber( String str ) 
	{
		boolean containsNumber = false;
	    if ( ! StockManUtilities.isEmpty( str ) )
		    for ( char c : str.toCharArray() ) 
		    {
		        if ( Character.isDigit( c ) ) 
		            containsNumber = true;
		    }
	    return containsNumber;
	}
	
	public static ArrayList<String> validateLogin( String username, String password )
	{
		
		ArrayList<String> errors = new ArrayList<String>();
		if ( username.length() < 7 || username.length() > 100 )
			errors.add( "User Name must be between 7 and 100 characters in length." );
		if ( password.length() < 8 || password.length() > 50 )
			errors.add( "Password must be between 8 and 50 characters in length." );
		return errors;
	}
	
    public static boolean isValidEmail(String email) 
    {
        if (email == null || email.trim().isEmpty()) 
        {
            return false;
        }
        try 
        {
            InternetAddress emailAddr = new InternetAddress(email);
            emailAddr.validate(); // Throws AddressException if structure is invalid
            return true;
        } 
        catch (AddressException ex) 
        {
        	ex.printStackTrace();
            return false;
        }
    }

	public static boolean isEmpty( String inString )
	{
		boolean isEmpty = false;
		if ( inString == null )
			isEmpty = true;
		else
		{
			inString = inString.trim();
			if ( inString.length() == 0 )
				isEmpty = true;
		}
		return isEmpty;
	}
	
	public static String getSecureLogin( String username, String password )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");
        	
        	String endpointUrl = domainName + "/securityservices/rest/security/authentication";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "userId", username );
            jsonObject.put( "password", password );
            
            connection.setRequestProperty( "input", jsonObject.toJSONString() );
	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
           
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}

	
	public static String getNewVerificationCode( int authenticationProfileId, 
			                                     String verificationCodeMethod,
			                                     String mobilePhone,
			                                     String email )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");
        	
        	String endpointUrl = domainName + "/securityservices/rest/security/requestNewCode";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            if ( verificationCodeMethod == null || "NONE".equals( verificationCodeMethod ) )
            	verificationCodeMethod = "";
            if ( mobilePhone == null )
            	mobilePhone = "";
            if ( email == null )
            	email = "";
            
            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "authenticationProfileId", authenticationProfileId );
            jsonObject.put( "verificationCodeMethod", verificationCodeMethod );
            jsonObject.put( "mobilePhone", mobilePhone );
            jsonObject.put( "email", email );

            connection.setRequestProperty( "input", jsonObject.toJSONString() );
	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
            
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}

	public static String getRoles( String userId, String applicationCode )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");

        	String endpointUrl = domainName + "/securityservices/rest/security/roles";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "userId", userId );
            jsonObject.put( "applicationCode", applicationCode );
            
            connection.setRequestProperty( "input", jsonObject.toJSONString() );
	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
            
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "StockManUtilities - Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}

	public static String validateCode( int authenticationProfileId, String verificationCode )
	{
		// Return JSON representation of the ticker profile.
		String validationResult = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");
        	String endpointUrl = domainName + "/securityservices/rest/security/validate";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "authenticationProfileId", authenticationProfileId );
            jsonObject.put( "verificationCode", verificationCode );
            
            connection.setRequestProperty( "input", jsonObject.toJSONString() );
	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
            
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                validationResult = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return validationResult;
	}
	
	public static void loadUserRoles( UserBean user )
	{
		System.out.println("*********LOOK UP USER ROLES.**********");
		String userRolesJson = StockManUtilities.getRoles( user.getUserName(), Constants.APPLICATION_CODE );
		StockManUtilities.loadAuthenticationProfileBeanWithRoles( user.getLoginAuthenticationProfile(), userRolesJson );
		
		// Code specific to application implementing the service.
		boolean userHasRoleSecurity = false;
		for ( Map.Entry<String, ArrayList<String>> entry : user.getLoginAuthenticationProfile().getRolesForDepartment().entrySet() ) 
		{
			String departmentName = entry.getKey();
            System.out.println("Department: " + departmentName );
            for ( String roleName : entry.getValue() )
            {
        		if ( "HFM_STOCK_RESEARCH".equals( roleName ) )
        			userHasRoleSecurity = true;
            }
        }
		if ( ! userHasRoleSecurity )
			user.getErrors().add( "You do not have the role security to log into the Stock Man application." );

	}
	
	public static AuthenticationProfileBean loadAuthenticationProfileBean( String authenticationProfileJson )
	{
		
		AuthenticationProfileBean profile = null;
		
		try
		{
			JSONParser parser = new JSONParser();
			JSONArray jsonArray = ( JSONArray ) parser.parse( authenticationProfileJson );
			for ( Object obj : jsonArray ) 
			{
				profile = new AuthenticationProfileBean();
				
				JSONObject jsonObject = ( JSONObject ) obj; // Each element is a JSONObject

				long authenticationProfileId = ( long ) jsonObject.get("authenticationProfileId");
				profile.setAuthenticationProfileId( ( int ) authenticationProfileId );
				long organizationId = ( long ) jsonObject.get("organizationId");
				profile.setOrganizationId( ( int ) organizationId );
				profile.setUserId( ( String ) jsonObject.get( "userId" ) );
				profile.setFirstName( ( String ) jsonObject.get( "firstName" ) );
				profile.setLastName( ( String ) jsonObject.get( "lastName" ) );
				profile.setEmail( ( String ) jsonObject.get( "email" ) );
				profile.setMobilePhone( ( String ) jsonObject.get( "mobilePhone" ) );
				profile.setOfficePhone( ( String ) jsonObject.get( "officePhone" ) );
				profile.setOfficePhoneExt( ( String ) jsonObject.get( "officePhoneExt" ) );
				profile.setHomePhone( ( String ) jsonObject.get( "homePhone" ) );
				profile.setVerificationCodeMethod( ( String ) jsonObject.get( "verificationCodeMethod" ) );
				long failedLoginAttempts = ( long ) jsonObject.get("failedLoginAttempts");
				profile.setFailedLoginAttempts( ( int ) failedLoginAttempts );
				profile.setClientResult( ( String ) jsonObject.get( "clientResult" ) );
			}
		}
		catch( Exception e )
		{
			e.printStackTrace();
		}
		
		return profile;
	}
	
	public static void loadAuthenticationProfileBeanWithRoles( AuthenticationProfileBean profile, String rolesJson )
	{
		try
		{
			profile.getRolesForDepartment().clear();
			JSONParser parser = new JSONParser();
			JSONArray departmentArray = ( JSONArray ) parser.parse( rolesJson );
			for ( Object obj : departmentArray ) 
			{
				ArrayList<String> tempRoleArray = new ArrayList<String>();
				JSONObject jsonDepartmentObject = ( JSONObject ) obj; // Each element is a JSONObject
				String department = ( String ) jsonDepartmentObject.get( "department" );
				
				JSONArray roleArray = (JSONArray) jsonDepartmentObject.get( "roles" );
				for ( Object roleObj : roleArray )
				{
					JSONObject jsonRoleObject = ( JSONObject ) roleObj;
					String roleName = ( String ) jsonRoleObject.get( "role" );
					tempRoleArray.add( roleName );
				}
				profile.getRolesForDepartment().put( department, tempRoleArray );
			}
		}
		catch( Exception e )
		{
			e.printStackTrace();
		}
	}
	
	public static String padLeft( String text, int len, char padChar ) 
	{
        StringBuilder sb = new StringBuilder();
        if ( text.length() < len ) 
		{
            for ( int i = text.length(); i < len; i++ ) 
			{
                sb.append( padChar );
            }
            sb.append( text );
            return sb.toString();
        }
        return text;
    }

    public static String padRight( String text, int len, char padChar ) 
    {
        StringBuilder sb = new StringBuilder( text );
        if ( text.length() < len ) 
        {
            for ( int i = text.length(); i < len; i++ ) 
            {
                sb.append( padChar );
            }
            return sb.toString();
        }
        return text;
    }
    
    // For default time zone, pass in null for timezone parameter.
	public static String getCurrentTimestamp( String timezone )
	{
		// New York : "America/New_York"
		Instant instant = Instant.now();
		ZoneId desiredZone = null;
		if ( timezone == null )
			desiredZone = ZoneId.systemDefault();
		else
			desiredZone = ZoneId.of( timezone );
		
		ZonedDateTime zonedDateTime = instant.atZone(desiredZone);
		
        System.out.println("ZonedDateTime in " + desiredZone + ": " + zonedDateTime);

		String convertedTimestamp = zonedDateTime.toString();
		return convertedTimestamp;
	}
	
	public static String getCurrentNewYorkTime() // HHMM military time 
	{
		Instant instant = Instant.now();
		ZonedDateTime newYorkTime = instant.atZone(ZoneId.of("America/New_York"));
		int hour = newYorkTime.getHour();
		int minute = newYorkTime.getMinute();
		String hourStr = Integer.toString( hour );
		hourStr = padLeft( hourStr, 2, '0' );
		String minuteStr = Integer.toString( minute );
		minuteStr = padLeft( minuteStr, 2, '0' );
		System.out.println("current military New York time is " + hourStr + minuteStr );
		return hourStr + minuteStr;
	}
	
	
	private static MarketOpenBean getMarketOpen( String exchange )
	{
		MarketOpenBean open = null;
		
		String jsonMarketStatusResponse = getMarketOpenStatus( exchange );
		JSONParser parser = new JSONParser();
		try
		{
			JSONArray jsonMarketStatusArray = ( JSONArray ) parser.parse( jsonMarketStatusResponse );
			for ( Object obj : jsonMarketStatusArray ) 
			{
				open = new MarketOpenBean();
				JSONObject jsonObject = ( JSONObject ) obj; // Each element is a JSONObject
				open.setExchange( ( String ) jsonObject.get( "exchange" ) );
				open.setName( ( String ) jsonObject.get( "name" ) );
				open.setMarketOpen( ( boolean ) jsonObject.get( "isMarketOpen" ) );
				System.out.println( "Market status from API is " + open.isMarketOpen() );
			}
		}
		catch( Exception e )
		{
			e.printStackTrace();
		}
		
		return open;
	}
	
	public static String getMarketOpenStatus( String exchange )
	{
		// Return JSON representation of the market status (open or closed).
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	String endpointUrl = "https://financialmodelingprep.com/stable/exchange-market-hours";
        	endpointUrl += "?apikey=" + System.getenv("FMP_API_KEY");
        	endpointUrl += "&exchange=" + exchange;
        	
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}

	public static String getCurrentTickerAfterHoursProfile( String ticker )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	String endpointUrl = "https://financialmodelingprep.com/stable/aftermarket-trade";
        	endpointUrl += "?apikey=" + System.getenv("FMP_API_KEY");
        	endpointUrl += "&symbol=" + ticker;
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}

	public static String getCurrentTickerShortProfile( String ticker )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	String endpointUrl = "https://financialmodelingprep.com/stable/quote-short";
        	endpointUrl += "?apikey=" + System.getenv("FMP_API_KEY");
        	endpointUrl += "&symbol=" + ticker;
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}
	
	
	public static String getTickerTarget( String ticker )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	String endpointUrl = "https://financialmodelingprep.com/stable/price-target-consensus";
        	endpointUrl += "?apikey=" + System.getenv("FMP_API_KEY");
        	endpointUrl += "&symbol=" + ticker;
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}
	
	public static String getFinancialScores( String ticker )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	String endpointUrl = "https://financialmodelingprep.com/stable/financial-scores";
        	endpointUrl += "?apikey=" + System.getenv("FMP_API_KEY");
        	endpointUrl += "&symbol=" + ticker;
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}
	
	private static FinancialScoresBean loadFinancialScores( String symbol )
	{
		
		String financialScoresJson = getFinancialScores( symbol );
		
		FinancialScoresBean financialScores = null;
		
		JSONParser parser = new JSONParser();
		try
		{
			JSONArray jsonArray = ( JSONArray ) parser.parse( financialScoresJson );
			financialScores = new FinancialScoresBean();
			for ( Object obj : jsonArray ) 
			{
				Object numberObj = null;
				
				JSONObject jsonObject = ( JSONObject ) obj; // Each element is a JSONObject
				financialScores.setSymbol( ( String ) jsonObject.get( "symbol" ) );
				financialScores.setReportedCurrency( ( String ) jsonObject.get( "reportedCurrency" ) );
				
				numberObj = jsonObject.get("altmanZScore");
				if ( numberObj instanceof Long )
				{
					long priceLong = ( long ) jsonObject.get( "altmanZScore"  );
					financialScores.setAltmanZScore( Long.toString( priceLong ) );
				}
				else
				{
					double priceDouble = ( double ) jsonObject.get( "altmanZScore" );
					long rounded = Math.round( priceDouble );
					financialScores.setAltmanZScore( Long.toString( rounded ) );
				}

				numberObj = jsonObject.get("piotroskiScore");
				if ( numberObj instanceof Long )
				{
					long priceLong = ( long ) jsonObject.get( "piotroskiScore" );
					financialScores.setPiotroskiScore( Long.toString( priceLong ) );
				}
				else
				{
					double priceDouble = ( double ) jsonObject.get( "piotroskiScore" );
					financialScores.setPiotroskiScore( Double.toString( priceDouble ) );
				}

				numberObj = jsonObject.get("workingCapital");
				if ( numberObj instanceof Long )
				{
					long priceLong = ( long ) jsonObject.get( "workingCapital" );
					financialScores.setWorkingCapital( Long.toString( priceLong ) );
				}
				else
				{
					double priceDouble = ( double ) jsonObject.get( "workingCapital" );
					financialScores.setWorkingCapital( Double.toString( priceDouble ) );
				}

				numberObj = jsonObject.get("totalAssets");
				if ( numberObj instanceof Long )
				{
					long priceLong = ( long ) jsonObject.get( "totalAssets" );
					financialScores.setTotalAssets( Long.toString( priceLong ) );
				}
				else
				{
					double priceDouble = ( double ) jsonObject.get( "totalAssets" );
					financialScores.setTotalAssets( Double.toString( priceDouble ) );
				}

				numberObj = jsonObject.get("retainedEarnings");
				if ( numberObj instanceof Long )
				{
					long priceLong = ( long ) jsonObject.get( "retainedEarnings" );
					financialScores.setRetainedEarnings( Long.toString( priceLong ) );
				}
				else
				{
					double priceDouble = ( double ) jsonObject.get( "retainedEarnings" );
					financialScores.setRetainedEarnings( Double.toString( priceDouble ) );
				}

				numberObj = jsonObject.get("ebit");
				if ( numberObj instanceof Long )
				{
					long priceLong = ( long ) jsonObject.get( "ebit" );
					financialScores.setEbit( Long.toString( priceLong ) );
				}
				else
				{
					double priceDouble = ( double ) jsonObject.get( "ebit" );
					financialScores.setEbit( Double.toString( priceDouble ) );
				}

				numberObj = jsonObject.get("marketCap");
				if ( numberObj instanceof Long )
				{
					long priceLong = ( long ) jsonObject.get( "marketCap" );
					financialScores.setMarketCap( Long.toString( priceLong ) );
				}
				else
				{
					double priceDouble = ( double ) jsonObject.get( "marketCap" );
					financialScores.setMarketCap( Double.toString( priceDouble ) );
				}

				numberObj = jsonObject.get("totalLiabilities");
				if ( numberObj instanceof Long )
				{
					long priceLong = ( long ) jsonObject.get( "totalLiabilities" );
					financialScores.setTotalLiabilities( Long.toString( priceLong ) );
				}
				else
				{
					double priceDouble = ( double ) jsonObject.get( "totalLiabilities" );
					financialScores.setTotalLiabilities( Double.toString( priceDouble ) );
				}

				numberObj = jsonObject.get("revenue");
				if ( numberObj instanceof Long )
				{
					long priceLong = ( long ) jsonObject.get( "revenue" );
					financialScores.setRevenue( Long.toString( priceLong ) );
				}
				else
				{
					double priceDouble = ( double ) jsonObject.get( "revenue" );
					financialScores.setRevenue( Double.toString( priceDouble ) );
				}
			}
		}
		catch( Exception e )
		{
			e.printStackTrace();
		}
		
		return financialScores;
	
	}

	
	public static String getEarnings( String ticker )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	String endpointUrl = "https://financialmodelingprep.com/stable/earnings";
        	endpointUrl += "?apikey=" + System.getenv("FMP_API_KEY");
        	endpointUrl += "&symbol=" + ticker;
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}
	
	public static String getProfile( String ticker )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	String endpointUrl = "https://financialmodelingprep.com/stable/profile";
        	endpointUrl += "?apikey=" + System.getenv("FMP_API_KEY");
        	endpointUrl += "&symbol=" + ticker;
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}

	private static ArrayList<EarningsBean> loadEarnings( String symbol )
	{
		
		String earningsJson = getEarnings( symbol );
		
		ArrayList<EarningsBean> allEarnings = new ArrayList<EarningsBean>();
		
		JSONParser parser = new JSONParser();
		try
		{
			EarningsBean earnings = null;
			JSONArray jsonArray = ( JSONArray ) parser.parse( earningsJson );
			for ( Object obj : jsonArray ) 
			{
				earnings = new EarningsBean();
				Object numberObj = null;
				
				JSONObject jsonObject = ( JSONObject ) obj; // Each element is a JSONObject
				earnings.setSymbol( ( String ) jsonObject.get( "symbol" ) );
				earnings.setDate( ( String ) jsonObject.get( "date" ) );
				
				numberObj = jsonObject.get("epsActual");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long priceLong = ( long ) jsonObject.get( "epsActual"  );
						earnings.setEpsActual( Long.toString( priceLong ) );
					}
					else
					{
						double priceDouble = ( double ) jsonObject.get( "epsActual" );
						earnings.setEpsActual( Double.toString( priceDouble ) );
					}
				}
				
				numberObj = jsonObject.get("epsEstimated");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long priceLong = ( long ) jsonObject.get( "epsEstimated"  );
						earnings.setEpsEstimated( Long.toString( priceLong ) );
					}
					else
					{
						double priceDouble = ( double ) jsonObject.get( "epsEstimated" );
						earnings.setEpsEstimated( Double.toString( priceDouble ) );
					}
				}

				numberObj = jsonObject.get("revenueActual");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long priceLong = ( long ) jsonObject.get( "revenueActual"  );
						earnings.setRevenueActual( Long.toString( priceLong ) );
					}
					else
					{
						double priceDouble = ( double ) jsonObject.get( "revenueActual" );
						earnings.setRevenueActual( Double.toString( priceDouble ) );
					}
				}

				numberObj = jsonObject.get("revenueEstimated");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long priceLong = ( long ) jsonObject.get( "revenueEstimated"  );
						earnings.setRevenueEstimated( Long.toString( priceLong ) );
					}
					else
					{
						double priceDouble = ( double ) jsonObject.get( "revenueEstimated" );
						earnings.setRevenueEstimated( Double.toString( priceDouble ) );
					}
				}

				earnings.setLastUpdated( ( String ) jsonObject.get( "lastUpdated" ) );
				
				allEarnings.add( earnings );
			}
		}
		catch( Exception e )
		{
			e.printStackTrace();
		}
		
		return allEarnings;
	}


	public static ProfileBean loadProfile( String symbol )
	{
		
		String profileJson = getProfile( symbol );
		
		ProfileBean profile = null;
		
		JSONParser parser = new JSONParser();
		try
		{
			JSONArray jsonArray = ( JSONArray ) parser.parse( profileJson );
			for ( Object obj : jsonArray ) 
			{
				profile = new ProfileBean();
				Object numberObj = null;
				
				JSONObject jsonObject = ( JSONObject ) obj; // Each element is a JSONObject
				profile.setSymbol( ( String ) jsonObject.get( "symbol" ) );

				numberObj = jsonObject.get("price");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long numberLong = ( long ) jsonObject.get( "price"  );
						profile.setPrice( Long.toString( numberLong ) );
					}
					else
					{
						double numberDouble = ( double ) jsonObject.get( "price" );
						profile.setPrice( Double.toString( numberDouble ) );
					}
				}
				numberObj = jsonObject.get("marketCap");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long numberLong = ( long ) jsonObject.get( "marketCap"  );
						profile.setMarketCap( Long.toString( numberLong ) );
					}
					else
					{
						double numberDouble = ( double ) jsonObject.get( "marketCap" );
						profile.setMarketCap( Double.toString( numberDouble ) );
					}
				}
				numberObj = jsonObject.get("beta");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long numberLong = ( long ) jsonObject.get( "beta"  );
						profile.setBeta( Long.toString( numberLong ) );
					}
					else
					{
						double numberDouble = ( double ) jsonObject.get( "beta" );
						profile.setBeta( Double.toString( numberDouble ) );
					}
				}
				numberObj = jsonObject.get("lastDividend");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long numberLong = ( long ) jsonObject.get( "lastDividend"  );
						profile.setLastDividend( Long.toString( numberLong ) );
					}
					else
					{
						double numberDouble = ( double ) jsonObject.get( "lastDividend" );
						profile.setLastDividend( Double.toString( numberDouble ) );
					}
				}
				
				profile.setRange( ( String ) jsonObject.get( "range" ) );
				
				numberObj = jsonObject.get("change");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long numberLong = ( long ) jsonObject.get( "change"  );
						profile.setChange( Long.toString( numberLong ) );
					}
					else
					{
						double numberDouble = ( double ) jsonObject.get( "change" );
						profile.setChange( Double.toString( numberDouble ) );
					}
				}
				numberObj = jsonObject.get("changePercentage");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long numberLong = ( long ) jsonObject.get( "changePercentage"  );
						profile.setChangePercentage( Long.toString( numberLong ) );
					}
					else
					{
						double numberDouble = ( double ) jsonObject.get( "changePercentage" );
						long rounded = Math.round( numberDouble );
						profile.setChangePercentage( Double.toString( rounded ) );
					}
				}
				numberObj = jsonObject.get("averageVolume");
				if ( numberObj != null )
				{
					if ( numberObj instanceof Long )
					{
						long numberLong = ( long ) jsonObject.get( "averageVolume"  );
						profile.setAverageVolume( Long.toString( numberLong ) );
					}
					else
					{
						double numberDouble = ( double ) jsonObject.get( "averageVolume" );
						profile.setAverageVolume( Double.toString( numberDouble ) );
					}
				}
				profile.setCompanyName( ( String ) jsonObject.get( "companyName" ) );
				profile.setCurrency( ( String ) jsonObject.get( "currency" ) );
				profile.setCik( ( String ) jsonObject.get( "cik" ) );
				profile.setIsin( ( String ) jsonObject.get( "isin" ) );
				profile.setCusip( ( String ) jsonObject.get( "cusip" ) );
				profile.setExchangeFullName( ( String ) jsonObject.get( "exchangeFullName" ) );
				profile.setExchange( ( String ) jsonObject.get( "exchange" ) );
				profile.setIndustry( ( String ) jsonObject.get( "industry" ) );
				profile.setWebsite( ( String ) jsonObject.get( "website" ) );
				profile.setDescription( ( String ) jsonObject.get( "description" ) );
				profile.setCeo( ( String ) jsonObject.get( "ceo" ) );
				profile.setSector( ( String ) jsonObject.get( "sector" ) );
				profile.setCountry( ( String ) jsonObject.get( "country" ) );
				profile.setFullTimeEmployees( ( String ) jsonObject.get( "fullTimeEmployees" ) );
				profile.setPhone( ( String ) jsonObject.get( "phone" ) );
				profile.setAddress( ( String ) jsonObject.get( "address" ) );
				profile.setCity( ( String ) jsonObject.get( "city" ) );
				profile.setState( ( String ) jsonObject.get( "state" ) );
				profile.setZip( ( String ) jsonObject.get( "zip" ) );
				profile.setImage( ( String ) jsonObject.get( "image" ) );
				profile.setIpoDate( ( String ) jsonObject.get( "ipoDate" ) );
				profile.setDefaultImage( ( boolean ) jsonObject.get( "defaultImage" ) );
				profile.setEtf( ( boolean ) jsonObject.get( "isEtf" ) );
				profile.setAdr( ( boolean ) jsonObject.get( "isAdr" ) );
				profile.setFund( ( boolean ) jsonObject.get( "isFund" ) );
			}
		}
		catch( Exception e )
		{
			e.printStackTrace();
		}
		
		return profile;
	}


	public static String getRatingsSnapshot( String ticker )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	String endpointUrl = "https://financialmodelingprep.com/stable/ratings-snapshot";
        	endpointUrl += "?apikey=" + System.getenv("FMP_API_KEY");
        	endpointUrl += "&symbol=" + ticker;
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}

	private static RatingsSnapshotBean loadRatingsSnapshot( String symbol )
	{
		
		String ratingsJson = getRatingsSnapshot( symbol );
		
		RatingsSnapshotBean ratings = null;
		
		JSONParser parser = new JSONParser();
		try
		{
			JSONArray jsonArray = ( JSONArray ) parser.parse( ratingsJson );
			ratings = new RatingsSnapshotBean();
			for ( Object obj : jsonArray ) 
			{
				JSONObject jsonObject = ( JSONObject ) obj; // Each element is a JSONObject
				ratings.setSymbol( ( String ) jsonObject.get( "symbol" ) );
				ratings.setRating( ( String ) jsonObject.get( "rating" ) );
				ratings.setOverallScore( Long.toString( ( long ) jsonObject.get( "overallScore" ) ) );
				ratings.setDiscountedCashFlowScore( Long.toString( ( long ) jsonObject.get( "discountedCashFlowScore" ) ) );
				ratings.setReturnOnEquityScore( Long.toString( ( long ) jsonObject.get( "returnOnEquityScore" ) ) );
				ratings.setReturnOnAssetsScore( Long.toString( ( long ) jsonObject.get( "returnOnAssetsScore" ) ) );
				ratings.setDebtToEquityScore( Long.toString( ( long ) jsonObject.get( "debtToEquityScore" ) ) );
				ratings.setPriceToEarningsScore( Long.toString( ( long ) jsonObject.get( "priceToEarningsScore" ) ) );
				ratings.setPriceToBookScore( Long.toString( ( long ) jsonObject.get( "priceToBookScore" ) ) );
			}				
		}
		catch( Exception e )
		{
			e.printStackTrace();
		}
		
		return ratings;
	
	}
	
	private static String getTargetConsensus( String ticker, ArrayList<TargetBean> tickerTargetData )
	{
		boolean found = false;
		int i = 0;
		TargetBean target = null;
		while( i < tickerTargetData.size() && ! found )
		{
			target = tickerTargetData.get( i );
			if ( target.getSymbol().equalsIgnoreCase( ticker ) )
				found = true;
			else
				i++;
		}
		
		if ( found )
			return target.getTargetConsensus();
		else
			return null;
	}
	
	private static ArrayList<FilterDisplayBean> combineTargetResults( ArrayList<QuoteShortBean> tickerShortData,
																			 ArrayList<QuoteAfterHoursBean> tickerAfterHoursData,
																			 ArrayList<TargetBean> tickerTargetData )
	{
		ArrayList<FilterDisplayBean> displayData = new ArrayList<FilterDisplayBean>();
		
		for ( QuoteShortBean quoteShort : tickerShortData )
		{
			// Financial scores:
			//	- All results with an Altman-Z < 3.0, High probability of bankruptcy in next 2 years. 
			//	- All results with a Piotroski score < 5, Weak financial health. 
			FinancialScoresBean financialScoresBean = loadFinancialScores( quoteShort.getSymbol() );
			RatingsSnapshotBean ratings = loadRatingsSnapshot( quoteShort.getSymbol() );
			ArrayList<EarningsBean> allEarnings = loadEarnings( quoteShort.getSymbol() );

			FilterDisplayBean display = new FilterDisplayBean();
			display.setSymbol( quoteShort.getSymbol() );
			display.setPrice( quoteShort.getPrice() );
			display.setVolume( quoteShort.getVolume() );
			String targetConsensus = getTargetConsensus( quoteShort.getSymbol(), tickerTargetData );
			display.setTargetConsensus( targetConsensus );
			display.setRating( ratings.getRating() );
			display.setAltmanZScore( financialScoresBean.getAltmanZScore() );
			display.setPiotroskiScore( financialScoresBean.getPiotroskiScore() );
			display.getAllEarnings().clear();
			display.getAllEarnings().addAll( allEarnings );
			display.setTimestamp( quoteShort.getTimestamp() );
			displayData.add( display );
		}

		for ( QuoteAfterHoursBean after : tickerAfterHoursData )
		{
			// Financial scores:
			//	- All results with an Altman-Z < 3.0, High probability of bankruptcy in next 2 years. 
			//	- All results with a Piotroski score < 5, Weak financial health. 
			FinancialScoresBean financialScoresBean = loadFinancialScores( after.getSymbol() );
			RatingsSnapshotBean ratings = loadRatingsSnapshot( after.getSymbol() );
			ArrayList<EarningsBean> allEarnings = loadEarnings( after.getSymbol() );
			
			FilterDisplayBean display = new FilterDisplayBean();
			display.setSymbol( after.getSymbol() );
			display.setPrice( after.getPrice() );
			String targetConsensus = getTargetConsensus( after.getSymbol(), tickerTargetData );
			display.setTargetConsensus( targetConsensus );
			display.setRating( ratings.getRating() );
			display.setAltmanZScore( financialScoresBean.getAltmanZScore() );
			display.setPiotroskiScore( financialScoresBean.getPiotroskiScore() );
			display.getAllEarnings().clear();
			display.getAllEarnings().addAll( allEarnings );
			display.setTimestamp( after.getTimestamp() );
			displayData.add( display );
		}
		
		return displayData;
	}
	
	public static ArrayList<FilterDisplayBean> displayPriceToTarget( String tickers )
	{
		// parse tickers
		ArrayList<String> tickerList = new ArrayList<String>();
		String ticker = "";
		for ( Character c : tickers.toCharArray() )
			if ( c.compareTo( ',' ) != 0 )
				ticker += c;
			else
			{
				if ( ticker.length() > 0 )
				{
					ticker = ticker.trim();
					tickerList.add( ticker );
				}
				ticker = "";
			}
		
		// Pick up the last ticker on the list (or the only ticker on the list) 
		if ( ticker.length() > 0 )
		{
			ticker = ticker.trim();
			tickerList.add( ticker );
		}
		
		// First, get the ticker data
		// See if this is after hours.
		String currentNewYorkTime = getCurrentNewYorkTime();
		MarketOpenBean open = getMarketOpen( "nasdaq" );
		if ( open.isMarketOpen() )
		{
			System.out.println( "New York Time " + currentNewYorkTime + ": Loading trading hours data." );
		}
		else
		{
			System.out.println( "New York Time " + currentNewYorkTime + ": Loading after hours data." );
		}
		
		String currentTimestamp = getCurrentTimestamp( "America/New_York" );
		
		ArrayList<QuoteShortBean> tickerShortData = new ArrayList<QuoteShortBean>();
		ArrayList<QuoteAfterHoursBean> tickerAfterHoursData = new ArrayList<QuoteAfterHoursBean>();

		if ( ! open.isMarketOpen() )
		{
			for ( String element : tickerList )
			{
				String jsonAfterHoursResponse = getCurrentTickerAfterHoursProfile( element );
				JSONParser parser = new JSONParser();
				try
				{
					JSONArray jsonAfterHoursArray = ( JSONArray ) parser.parse( jsonAfterHoursResponse );
					QuoteAfterHoursBean returnAfterHoursData = new QuoteAfterHoursBean();
					for ( Object obj : jsonAfterHoursArray ) 
					{
						Object numberObj = null;
						
						JSONObject jsonObject = ( JSONObject ) obj; // Each element is a JSONObject
						returnAfterHoursData.setSymbol( ( String ) jsonObject.get( "symbol" ) );
						
						numberObj = jsonObject.get("price");
						if ( numberObj instanceof Long )
						{
							long priceDouble = ( long ) jsonObject.get( "price" );
							returnAfterHoursData.setPrice( Long.toString( priceDouble ) );
						}
						else
						{
							double priceDouble = ( double ) jsonObject.get( "price" );
							returnAfterHoursData.setPrice( Double.toString( priceDouble ) );
						}

						numberObj = jsonObject.get("tradeSize");
						if ( numberObj != null )
						{
							if ( numberObj instanceof Long )
							{
								long tradeSizeDouble = ( long ) jsonObject.get( "tradeSize" );
								returnAfterHoursData.setTradeSize( Long.toString( tradeSizeDouble ) );
							}
							else
							{
								double tradeSizeDouble = ( double ) jsonObject.get( "tradeSize" );
								returnAfterHoursData.setTradeSize( Double.toString( tradeSizeDouble ) );
							}
						}
						
						returnAfterHoursData.setTimestamp( currentTimestamp );
						tickerAfterHoursData.add( returnAfterHoursData );
					}
				}
				catch( Exception e )
				{
					e.printStackTrace();
				}
			}
		} // after hours
		else
		{
			for ( String element : tickerList )
			{
				String jsonShortProfileResponse = getCurrentTickerShortProfile( element );
				JSONParser parser = new JSONParser();
				try
				{
					JSONArray jsonShortProfileArray = ( JSONArray ) parser.parse( jsonShortProfileResponse );
					QuoteShortBean returnTickerShortData = new QuoteShortBean();
					for ( Object obj : jsonShortProfileArray ) 
					{
						Object numberObj = null;
						
						JSONObject jsonObject = ( JSONObject ) obj; // Each element is a JSONObject
						returnTickerShortData.setSymbol( ( String ) jsonObject.get( "symbol" ) );
						
						numberObj = jsonObject.get("price");
						if ( numberObj instanceof Long )
						{
							long priceDouble = ( long ) jsonObject.get( "price" );
							returnTickerShortData.setPrice( Long.toString( priceDouble ) );
						}
						else
						{
							double priceDouble = ( double ) jsonObject.get( "price" );
							returnTickerShortData.setPrice( Double.toString( priceDouble ) );
						}
	
						numberObj = jsonObject.get("change");
						if ( numberObj instanceof Long )
						{
							long changeDouble = ( long ) jsonObject.get( "change" );
							returnTickerShortData.setChange( Long.toString( changeDouble ) );
						}
						else
						{
							double changeDouble = ( double ) jsonObject.get( "change" );
							returnTickerShortData.setChange( Double.toString( changeDouble ) );
						}
						
						numberObj = jsonObject.get("volume");
						if ( numberObj instanceof Long )
						{
							long volumeDouble = ( long ) jsonObject.get( "volume" );
							returnTickerShortData.setVolume( Long.toString( volumeDouble ) );
						}
						else
						{
							double volumeDouble = ( double ) jsonObject.get( "volume" );
							returnTickerShortData.setVolume( Double.toString( volumeDouble ) );
						}
						
						returnTickerShortData.setTimestamp( currentTimestamp );
						tickerShortData.add( returnTickerShortData );
					}
				}
				catch( Exception e )
				{
					e.printStackTrace();
				}
			}
		}

		// Second, get the ticker target data
		ArrayList<TargetBean> tickerTargetData = new ArrayList<TargetBean>();
		for ( String element : tickerList )
		{
			String jsonTargetResponse = getTickerTarget( element );
			JSONParser parser = new JSONParser();
			try
			{
				JSONArray jsonTargetArray = ( JSONArray ) parser.parse( jsonTargetResponse );
				TargetBean returnTargetData = new TargetBean();
				for ( Object obj : jsonTargetArray ) 
				{
					Object numberObj = null;
					
					JSONObject jsonObject = ( JSONObject ) obj; // Each element is a JSONObject
					returnTargetData.setSymbol( ( String ) jsonObject.get( "symbol" ) );
					
					numberObj = jsonObject.get("targetHigh");
					if ( numberObj instanceof Long )
					{
						long targetHighDouble = ( long ) jsonObject.get( "targetHigh" );
						returnTargetData.setTargetHigh( Long.toString( targetHighDouble ) );
					}
					else
					{
						double targetHighDouble = ( double ) jsonObject.get( "targetHigh" );
						returnTargetData.setTargetHigh( Double.toString( targetHighDouble ) );
					}
					
					numberObj = jsonObject.get("targetLow");
					if ( numberObj instanceof Long )
					{
						long targetLowDouble = ( long ) jsonObject.get( "targetLow" );
						returnTargetData.setTargetLow( Long.toString( targetLowDouble ) );
					}
					else
					{
						double targetLowDouble = ( double ) jsonObject.get( "targetLow" );
						returnTargetData.setTargetLow( Double.toString( targetLowDouble ) );
					}
					
					numberObj = jsonObject.get("targetConsensus");
					if ( numberObj instanceof Long )
					{
						long targetConsensusDouble = ( long ) jsonObject.get( "targetConsensus" );
						returnTargetData.setTargetConsensus( Long.toString( targetConsensusDouble ) );
					}
					else
					{
						double targetConsensusDouble = ( double ) jsonObject.get( "targetConsensus" );
						returnTargetData.setTargetConsensus( Double.toString( targetConsensusDouble ) );
					}
					
					numberObj = jsonObject.get("targetMedian");
					if ( numberObj instanceof Long )
					{
						long targetMedianDouble = ( long ) jsonObject.get( "targetMedian" );
						returnTargetData.setTargetMedian( Long.toString( targetMedianDouble ) );
					}
					else
					{
						double targetMedianDouble = ( double ) jsonObject.get( "targetMedian" );
						returnTargetData.setTargetMedian( Double.toString( targetMedianDouble ) );
					}
					
					returnTargetData.setTimestamp( currentTimestamp );
					tickerTargetData.add( returnTargetData );
				}
			}
			catch( Exception e )
			{
				e.printStackTrace();
			}
		}

		ArrayList<FilterDisplayBean> displayData = combineTargetResults( tickerShortData, tickerAfterHoursData, tickerTargetData );
		return displayData;
	}
	
	public static double stringToDouble( String input )
	{
		double output = 0;
		try
		{
			output = Double.parseDouble( input );
		}
		catch( Exception e )
		{
			System.out.println( "Failed to convert " + input + " to double." );
			e.printStackTrace();
		}
		return output;
	}
	
	public static String getUpside( String currentPrice, String targetPrice )
	{
		String upside = null;
		
		double current = 0;
		double target = 0;
		long rounded = 0;
		try
		{
			current = Double.parseDouble( currentPrice );
		}
		catch( Exception e )
		{
			e.printStackTrace();
			System.out.println( "Could not parse currentPrice to double: " + currentPrice );
		}
		try
		{
			target = Double.parseDouble( targetPrice );
		}
		catch( Exception e )
		{
			e.printStackTrace();
			System.out.println( "Could not parse targetPrice to double: " + targetPrice );
		}
		
		double x = target - current;
		
		double y = x/current;
		
		y = y * 100; // convert to percentage
		
		rounded = Math.round( y );
		
		upside = Long.toString( rounded );
		
		return upside;
	}
	
	public static String formatToDollar( String numberStr ) 
	{
		if (numberStr == null || numberStr.trim().isEmpty()) 
		{
		    return "$0.00";
		}
		
		try 
		{
		    // Clean up the string (remove accidental leading/trailing spaces)
		    String cleanInput = numberStr.trim();
		    
		    // Convert the string to a BigDecimal for monetary precision
		    BigDecimal amount = new BigDecimal(cleanInput);
		    
		    // Get the standard US dollar currency instance
		    NumberFormat dollarFormatter = NumberFormat.getCurrencyInstance(Locale.US);
		    
		    // Format and return the currency string
		    return dollarFormatter.format(amount);
		    
		} 
		catch (NumberFormatException e) 
		{
		    // Handle invalid number strings gracefully
		    System.out.println("Invalid number format: " + numberStr);
		    return "$0.00";
		}
	}
	
	public static String getOrganization( String organizationName )
	{
		// Return JSON representation of the organization.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");
        	String endpointUrl = domainName + "/securityservices/rest/security/getOrganization";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "organizationName", organizationName );
            System.out.println("StoccManUtilities.getOrganization - organization name " + organizationName);
            
            connection.setRequestProperty( "input", jsonObject.toJSONString() );
	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
            
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}
	
	public static String addNewCustomer( AuthenticationProfileBean newCustomerProfile )
	{
		// Return JSON result.
		String returnJsonResult = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");
        	String endpointUrl = domainName + "/securityservices/rest/security/newCustomerProfile";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "POST" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "authenticationProfileId", newCustomerProfile.getAuthenticationProfileId() );
            jsonObject.put( "organizationId", newCustomerProfile.getOrganizationId() );
            jsonObject.put( "userId", newCustomerProfile.getUserId() );
            jsonObject.put( "textPassword", newCustomerProfile.getTextPassword() );
            jsonObject.put( "password", newCustomerProfile.getPassword() );
            jsonObject.put( "salt", newCustomerProfile.getSalt() );
            jsonObject.put( "firstName", newCustomerProfile.getFirstName() );
            jsonObject.put( "lastName", newCustomerProfile.getLastName() );
            jsonObject.put( "email", newCustomerProfile.getEmail() );
            jsonObject.put( "mobilePhone", newCustomerProfile.getMobilePhone() );
            jsonObject.put( "officePhone", newCustomerProfile.getOfficePhone() );
            jsonObject.put( "officePhoneExt", newCustomerProfile.getOfficePhoneExt() );
            jsonObject.put( "homePhone", newCustomerProfile.getHomePhone() );
            jsonObject.put( "failedLoginAttempts", newCustomerProfile.getFailedLoginAttempts() );
            jsonObject.put( "verificationCodeMethod", newCustomerProfile.getVerificationCodeMethod() );
            jsonObject.put( "clientResult", newCustomerProfile.getClientResult() );
            
            connection.setRequestProperty( "input", jsonObject.toJSONString() );
	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
            
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnJsonResult = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in POST request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return returnJsonResult;
	}
	
	public static String addNewCustomerRole( int organizationId, int authenticationProfileId )
	{
		// Return JSON result.
		String returnJsonResult = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");
        	String endpointUrl = domainName + "/securityservices/rest/security/newCustomerRole";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "POST" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "authenticationProfileId", authenticationProfileId );
            jsonObject.put( "organizationId", organizationId );
            jsonObject.put( "applicationCode", Constants.APPLICATION_CODE );
            jsonObject.put( "departmentCode", "STOCKMAN_USER" );
            jsonObject.put( "roleName", "HFM_STOCK_RESEARCH" );
            connection.setRequestProperty( "input", jsonObject.toJSONString() );
	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
            
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnJsonResult = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in POST request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return returnJsonResult;
	}
	
	public static OrganizationBean loadOrganizationBean( String organizationJson )
	{
		OrganizationBean organization = null;
		
		try
		{
			JSONParser parser = new JSONParser();
			JSONArray jsonArray = ( JSONArray ) parser.parse( organizationJson );
			for ( Object obj : jsonArray ) 
			{
				organization = new OrganizationBean();
				
				JSONObject jsonObject = ( JSONObject ) obj; // Each element is a JSONObject

				long organizationId = ( long ) jsonObject.get("organizationId");
				organization.setOrganizationId( ( int ) organizationId );
				organization.setOrganizationName( ( String ) jsonObject.get( "organizationName" ) );
				organization.setOrganizationAddress( ( String ) jsonObject.get( "organizationAddress" ) );
				organization.setOrganizationCity( ( String ) jsonObject.get( "organizationCity" ) );
				organization.setOrganizationState( ( String ) jsonObject.get( "organizationState" ) );
				organization.setOrganizationZip( ( String ) jsonObject.get( "organizationZip" ) );
				organization.setOrganizationZipExt( ( String ) jsonObject.get( "organizationZipExt" ) );
				organization.setPrimaryUrl( ( String ) jsonObject.get( "primaryUrl" ) );
				organization.setOrganizationDescription( ( String ) jsonObject.get( "organizationDescription" ) );
			}
		}
		catch( Exception e )
		{
			e.printStackTrace();
		}
		
		return organization;
	}
	
	public static void validatePassword( String textPassword, ArrayList<String> errors )
	{
		if ( StockManUtilities.isEmpty( textPassword ) )
			errors.add( "Password required." );
		else
		if ( ! containsNumber( textPassword ) )
			errors.add( "password must contain at least one number." );
		if ( textPassword.length() < 8 || textPassword.length() > 50 )
			errors.add( "Password must be 8 to 50 characters in length." );
		if ( textPassword.contains( " " ) )
			errors.add( "Password cannot contain whitespace." );
	}

	public static void validateAuthenticationProfile( AuthenticationProfileBean user, ArrayList<String> errors )
	{
		if ( user.getOrganizationId() == 0 )
			errors.add( "Please select the organization this user belongs to." );

		if ( StockManUtilities.isEmpty( user.getFirstName() ) )
			errors.add( "The First Name name is required." );
		if ( StockManUtilities.isEmpty( user.getLastName() ) )
			errors.add( "The Last Name name is required." );

		if ( ! StockManUtilities.isValidEmail( user.getEmail() ) )
			errors.add( "Invalid email address.  Valid email is required." );

		if ( StockManUtilities.isEmpty( user.getMobilePhone() ) )
			errors.add( "Mobile Phone is required." );
		else
		if ( user.getMobilePhone().length() < 10 || user.getMobilePhone().length() > 12 )
			errors.add( "Mobile Phone must be 10 to 12 characters in length." );
		
		boolean needPasswordValidation = true;
		if ( user.getAuthenticationProfileId() > 0 ) // If this is from the edit function
			if ( StockManUtilities.isEmpty( user.getTextPassword() ) ) // Password should be left alone
				needPasswordValidation = false;
		if ( needPasswordValidation )
		{
			if ( StockManUtilities.isEmpty( user.getTextPassword() ) )
				errors.add( "Password required." );
			else
			if ( ! containsNumber( user.getTextPassword() ) )
				errors.add( "password must contain at least one number." );
			if ( user.getTextPassword().length() < 8 || user.getTextPassword().length() > 50 )
				errors.add( "Password must be 8 to 50 characters in length." );
			if ( user.getTextPassword().contains( " " ) )
				errors.add( "Password cannot contain whitespace." );
		}
		
		if ( StockManUtilities.isEmpty( user.getUserId() ) )
			errors.add( "User ID is required." );
		else
		if ( user.getUserId().length() < 8 || user.getUserId().length() > 50 )
			errors.add( "User ID must be 8 to 50 characters in length." );
		
//		if ( StockManUtilities.isEmpty( user.getVerificationCodeMethod() ) || "NONE".equals( user.getVerificationCodeMethod() ) )
//			errors.add( "Please select a method for verification code delivery." );
	}
	
	public static boolean isKnownBadBot( String userAgent ) 
	{
		String lowerUA = userAgent.toLowerCase();
		// Add basic patterns of known bad scrapers/tools
		return lowerUA.contains("libwww-perl") || 
	           lowerUA.contains("scrapy") || 
	           lowerUA.contains("httpclient") ||
	           lowerUA.contains("python-requests");
	}

	/**
	 * Call REST service to send the email.  Since the session configuration is a jndi entry, 
	 * this call will work with any valid smtp host.
	 * @param sessionJndi - jndi entry to support the desired smtp host.
	 * @param from
	 * @param to
	 * @param subject
	 * @param text
	 * @return
	 * @throws Exception
	 */
	public static String sendEmail( String sessionJndi,
            					    String from,
            					    String to,
            					    String subject,
            					    String text ) throws Exception
	{
		// Return JSON result.
		String returnJsonResult = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");
        	String endpointUrl = domainName + "/securityservices/rest/security/sendEmail";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "POST" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "sessionJndi", sessionJndi );
            jsonObject.put( "from", from );
            jsonObject.put( "to", to );
            jsonObject.put( "subject", subject );
            jsonObject.put( "text", text );
            connection.setRequestProperty( "input", jsonObject.toJSONString() );

	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
            
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnJsonResult = content.toString();
//	                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in POST request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return returnJsonResult;
	}

	/**
	 * Call REST service to look up the authentication profile by organization ID + email address. 
	 * @param sessionJndi - jndi entry to support the desired smtp host.
	 * @param from
	 * @param to
	 * @param subject
	 * @param text
	 * @return
	 * @throws Exception
	 */
	public static String retrieveAuthenticationProfileForEmail( int organizationId, String email )
	{
		// Return JSON result.
		String returnJsonResult = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");
        	String endpointUrl = domainName + "/securityservices/rest/security/getProfileForEmail";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "organizationId", organizationId );
            jsonObject.put( "email", email );
            connection.setRequestProperty( "input", jsonObject.toJSONString() );

	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
            
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnJsonResult = content.toString();
//	                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in POST request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return returnJsonResult;
	}
	

	/**
	 * Call REST service to look up the authentication profile by organization ID + email address. 
	 * @param sessionJndi - jndi entry to support the desired smtp host.
	 * @param from
	 * @param to
	 * @param subject
	 * @param text
	 * @return
	 * @throws Exception
	 */
	public static String retrieveAuthenticationProfileForUserId( int organizationId, String userId )
	{
		// Return JSON result.
		String returnJsonResult = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");
        	String endpointUrl = domainName + "/securityservices/rest/security/getProfileForUserId";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "GET" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "organizationId", organizationId );
            jsonObject.put( "userId", userId );
            connection.setRequestProperty( "input", jsonObject.toJSONString() );

	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
            
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnJsonResult = content.toString();
//	                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in POST request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return returnJsonResult;
	}
	
	public static String setPassword( int authenticationProfileId, String textPassword )
	{
		// Return JSON representation of the ticker profile.
		String returnList = null;
        try 
        {
            // 1. Define the URL of the REST endpoint
        	Context ctx = new InitialContext();
        	String domainName = ( String ) ctx.lookup("java:global/restServiceDomain");
        	
        	String endpointUrl = domainName + "/securityservices/rest/security/setPassword";
            @SuppressWarnings("deprecation")
			URL url = new URL( endpointUrl );

            // 2. Open a connection
            HttpURLConnection connection = ( HttpURLConnection ) url.openConnection();

            // 3. Set the request method (e.g., GET, POST, PUT, DELETE)
            connection.setRequestMethod( "PUT" );

            // 4. Set request headers (optional, but often necessary for content type, authorization, etc.)
            connection.setRequestProperty("Accept", "application/json");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put( "authenticationProfileId", authenticationProfileId );
            jsonObject.put( "textPassword", textPassword );
            
            connection.setRequestProperty( "input", jsonObject.toJSONString() );
	   	    ctx = new InitialContext();
	   	    String restKey = ( String ) ctx.lookup("java:global/restKey");
            connection.setRequestProperty( "authorization", restKey );
           
            // 5. Get the response code
            int responseCode = connection.getResponseCode();

            // 6. Read the response
            if ( responseCode == HttpURLConnection.HTTP_OK ) 
            {
                BufferedReader in = new BufferedReader( new InputStreamReader( connection.getInputStream() ) );
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ( ( inputLine = in.readLine() ) != null ) 
                {
                    content.append( inputLine );
                }
                in.close();
                returnList = content.toString();
//                System.out.println( "Response Body: " + content.toString() );
            } 
            else 
            {
                System.out.println( "Error in GET request: " + responseCode );
            }

            // 7. Disconnect the connection
            connection.disconnect();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        catch (NamingException e) 
        {
            e.printStackTrace();
        }
		return returnList;
	}

	public static synchronized String generateAuthenticationCode()
	{
		SecureRandom random = new SecureRandom();
        // Generate a number between 0 and 999999
        int number = random.nextInt( 1000000 ); 
        
        // Format to ensure 6 digits with leading zeros if necessary
        String code = String.format("%06d", number);
        
        return code;
	}
}
