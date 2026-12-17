<#-- @ftlvariable name="" type="com.template.common.SwaggerDocsResource.SwaggerDocsView" -->
<!DOCTYPE html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <title>Dropwizard API Docs</title>
    <link rel="stylesheet" type="text/css" href="/swagger-static/swagger-ui.css" />
    <link rel="icon" type="image/png" href="/swagger-static/favicon-32x32.png" sizes="32x32" />
    <link rel="icon" type="image/png" href="/swagger-static/favicon-16x16.png" sizes="16x16" />
    <style>
      html {
        box-sizing: border-box;
        overflow-y: scroll;
      }
      *, *:before, *:after {
        box-sizing: inherit;
      }
      body {
        margin: 0;
        background: #fafafa;
      }
    </style>
  </head>
  <body>
    <div id="swagger-ui"></div>
    <script src="/swagger-static/swagger-ui-bundle.js"></script>
    <script src="/swagger-static/swagger-ui-standalone-preset.js"></script>
    <script>
      window.onload = function() {
        window.ui = SwaggerUIBundle({
          url: "/docs-json",
          validatorUrl: null,
          dom_id: "#swagger-ui",
          deepLinking: true,
          supportedSubmitMethods: ["get", "post", "put", "delete", "patch"],
          docExpansion: "list",
          tagsSorter: "alpha",
          operationsSorter: "alpha",
          defaultModelRendering: "schema",
          presets: [
            SwaggerUIBundle.presets.apis,
            SwaggerUIStandalonePreset
          ],
          plugins: [
            SwaggerUIBundle.plugins.DownloadUrl
          ],
          layout: "StandaloneLayout",
          persistAuthorization: true
        });
      };
    </script>
  </body>
</html>
