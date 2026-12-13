package walkbot.telegram;

import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class ProxySettings {

    private static final String SUPPORTED_SCHEME = "http";
    private static final String FORMAT_HINT = "ожидается http://host:port или http://user:password@host:port";
    private static final String TUNNELING_SCHEMES_PROPERTY = "jdk.http.auth.tunneling.disabledSchemes";
    private static final String AUTHORIZATION_HEADER = "Proxy-Authorization";

    private final InetSocketAddress address;
    private final String authorization;

    private ProxySettings(InetSocketAddress address, String authorization) {
        this.address = address;
        this.authorization = authorization;
    }

    public static ProxySettings parse(String url) {
        URI uri = toUri(url);
        if (!SUPPORTED_SCHEME.equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalArgumentException("Поддерживается только HTTP-прокси, " + FORMAT_HINT);
        }
        if (uri.getHost() == null || uri.getPort() == -1) {
            throw new IllegalArgumentException("В адресе прокси нужны хост и порт, " + FORMAT_HINT);
        }
        InetSocketAddress address = InetSocketAddress.createUnresolved(uri.getHost(), uri.getPort());
        String authorization = parseAuthorization(uri.getUserInfo());
        if (authorization != null) {
            // java не передаёт basic-авторизацию прокси в https-туннель, пока это не разрешено явно;
            // свойство читается при создании первого http-клиента, поэтому прокси разбираем раньше всего
            System.setProperty(TUNNELING_SCHEMES_PROPERTY, "");
        }
        return new ProxySettings(address, authorization);
    }

    public void applyTo(HttpClient.Builder builder) {
        builder.proxy(ProxySelector.of(address));
    }

    // заголовок ставим сами, а не через Authenticator: с ним ответ telegram 401 на неверный токен
    // превращается в ошибку соединения
    public void applyTo(HttpRequest.Builder builder) {
        if (authorization != null) {
            builder.header(AUTHORIZATION_HEADER, authorization);
        }
    }

    @Override
    public String toString() {
        return address.getHostString() + ":" + address.getPort();
    }

    private static URI toUri(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Адрес прокси пустой, " + FORMAT_HINT);
        }
        try {
            return new URI(url.strip());
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Некорректный адрес прокси, " + FORMAT_HINT);
        }
    }

    private static String parseAuthorization(String userInfo) {
        if (userInfo == null) {
            return null;
        }
        int separator = userInfo.indexOf(':');
        if (separator <= 0) {
            throw new IllegalArgumentException("Для прокси нужны и логин, и пароль, " + FORMAT_HINT);
        }
        return "Basic " + Base64.getEncoder().encodeToString(userInfo.getBytes(StandardCharsets.UTF_8));
    }
}
