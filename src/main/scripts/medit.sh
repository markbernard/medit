#!/bin/bash
exec java -jar -DMEDIT_LOG_LEVEL=WARN /opt/medit/medit-1.7.0.jar $@
