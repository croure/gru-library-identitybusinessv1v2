/*
 * Copyright (c) 2002-2026, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.identitystore.v1.web.rs.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Tests of the JSON contract of the v1 identity DTOs: the key names the identity store v1 API exchanges.
 */
public class IdentityDtoTest
{
    private static final String JSON_IDENTITY = "{\"identity\":{\"connection_id\":\"cnx-1\",\"customer_id\":\"cust-1\","
            + "\"attributes\":{\"email\":{\"key\":\"email\",\"value\":\"a@b.fr\",\"type\":\"string\",\"certified\":true}}}}";

    @Test
    public void testSerializationUsesTheApiKeys( ) throws Exception
    {
        final AttributeDto attribute = new AttributeDto( );
        attribute.setKey( "email" );
        attribute.setValue( "a@b.fr" );
        attribute.setType( "string" );
        final Map<String, AttributeDto> mapAttributes = new HashMap<>( );
        mapAttributes.put( "email", attribute );
        final IdentityDto identity = new IdentityDto( );
        identity.setConnectionId( "cnx-1" );
        identity.setCustomerId( "cust-1" );
        identity.setAttributes( mapAttributes );

        final JsonNode root = new ObjectMapper( ).enable( SerializationFeature.WRAP_ROOT_VALUE ).valueToTree( identity );

        final JsonNode node = root.get( "identity" );
        assertEquals( "cnx-1", node.get( "connection_id" ).asText( ), "connection_id must be written" );
        assertEquals( "cust-1", node.get( "customer_id" ).asText( ), "customer_id must be written" );
        final JsonNode email = node.get( "attributes" ).get( "email" );
        assertEquals( "email", email.get( "key" ).asText( ), "the attribute key must be written" );
        assertEquals( "a@b.fr", email.get( "value" ).asText( ), "the attribute value must be written" );
        assertEquals( "string", email.get( "type" ).asText( ), "the attribute type must be written" );
        assertFalse( email.get( "certified" ).asBoolean( ), "an attribute not certified must be written as such" );
    }

    @Test
    public void testDeserializationReadsTheApiKeys( ) throws Exception
    {
        final ObjectMapper mapper = new ObjectMapper( ).enable( DeserializationFeature.UNWRAP_ROOT_VALUE )
                .disable( DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES );

        final IdentityDto identity = mapper.readValue( JSON_IDENTITY, IdentityDto.class );

        assertEquals( "cnx-1", identity.getConnectionId( ), "connection_id must be read" );
        assertEquals( "cust-1", identity.getCustomerId( ), "customer_id must be read" );
        final AttributeDto email = identity.getAttributes( ).get( "email" );
        assertEquals( "a@b.fr", email.getValue( ), "the attribute value must be read" );
        assertTrue( email.getCertified( ), "certified must be read" );
    }
}
