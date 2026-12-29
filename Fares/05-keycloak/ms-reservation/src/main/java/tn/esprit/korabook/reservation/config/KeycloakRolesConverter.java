package tn.esprit.korabook.reservation.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Extrait les rôles du jeton Keycloak :
 * - rôles du client  : resource_access.{clientId}.roles (user, admin)
 * - rôles du realm   : realm_access.roles
 * et les transforme en autorités Spring "ROLE_user", "ROLE_admin".
 */
public class KeycloakRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final String clientId;

    public KeycloakRolesConverter(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        List<GrantedAuthority> autorites = new ArrayList<>();
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        ajouter(autorites, realmAccess);
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess != null && resourceAccess.get(clientId) instanceof Map<?, ?> client) {
            ajouter(autorites, client);
        }
        return autorites;
    }

    private void ajouter(List<GrantedAuthority> autorites, Map<?, ?> acces) {
        if (acces != null && acces.get("roles") instanceof Collection<?> roles) {
            roles.forEach(r -> autorites.add(new SimpleGrantedAuthority("ROLE_" + r)));
        }
    }
}
