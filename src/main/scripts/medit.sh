#!/bin/bash
exec java -jar -DMEDIT_LOG_LEVEL=WARN /opt/medit/medit-1.8.0.jar $@
