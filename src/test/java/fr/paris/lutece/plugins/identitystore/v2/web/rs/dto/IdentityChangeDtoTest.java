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
package fr.paris.lutece.plugins.identitystore.v2.web.rs.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import fr.paris.lutece.plugins.identitystore.v2.web.rs.AuthorType;

/**
 * Tests of the JSON contract of the v2 identity change DTOs: the key names the identity store v2 API exchanges.
 */
public class IdentityChangeDtoTest
{
    @Test
    public void testIdentityChangeSerialization( ) throws Exception
    {
        final AuthorDto author = new AuthorDto( );
        author.setId( "user-1" );
        author.setType( AuthorType.TYPE_USER_OWNER.getTypeValue( ) );
        author.setApplicationCode( "MonCompte" );
        final AttributeDto attribute = new AttributeDto( );
        attribute.setKey( "birthdate" );
        attribute.setValue( "01/01/1990" );
        final Map<String, AttributeDto> mapAttributes = new HashMap<>( );
        mapAttributes.put( "birthdate", attribute );
        final IdentityDto identity = new IdentityDto( );
        identity.setConnectionId( "cnx-1" );
        identity.setAttributes( mapAttributes );
        final IdentityChangeDto change = new IdentityChangeDto( );
        change.setAuthor( author );
        change.setIdentity( identity );

        final JsonNode root = new ObjectMapper( ).enable( SerializationFeature.WRAP_ROOT_VALUE ).valueToTree( change );

        final JsonNode node = root.get( "identity_change" );
        assertEquals( "user-1", node.get( "author" ).get( "id" ).asText( ), "the author id must be written" );
        assertEquals( 1, node.get( "author" ).get( "type" ).asInt( ), "the author type must be its numeric value" );
        assertEquals( "MonCompte", node.get( "author" ).get( "application_code" ).asText( ), "the application code must be written" );
        assertEquals( "cnx-1", node.get( "identity" ).get( "connection_id" ).asText( ), "the identity must be written" );
        assertEquals( "01/01/1990", node.get( "identity" ).get( "attributes" ).get( "birthdate" ).get( "value" ).asText( ),
                "the attribute value must be written" );
    }

    @Test
    public void testResponseDeserialization( ) throws Exception
    {
        final ObjectMapper mapper = new ObjectMapper( ).enable( DeserializationFeature.UNWRAP_ROOT_VALUE )
                .disable( DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES );

        final ResponseDto response = mapper.readValue( "{\"response\":{\"status\":\"OK\",\"message\":\"done\"}}", ResponseDto.class );

        assertEquals( "OK", response.getStatus( ), "the status must be read" );
        assertEquals( "done", response.getMessage( ), "the message must be read" );
    }

    @Test
    public void testCertifiedAttributeRead( ) throws Exception
    {
        final AttributeDto attribute = new ObjectMapper( ).disable( DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES )
                .readValue( "{\"key\":\"email\",\"value\":\"a@b.fr\",\"certified\":true}", AttributeDto.class );

        assertTrue( attribute.isCertified( ), "certified must be read" );
    }
}
